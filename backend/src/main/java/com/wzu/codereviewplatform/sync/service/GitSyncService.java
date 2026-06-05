package com.wzu.codereviewplatform.sync.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzu.codereviewplatform.common.BusinessException;
import com.wzu.codereviewplatform.repository.entity.RepositoryEntity;
import com.wzu.codereviewplatform.repository.entity.RepositoryPlatform;
import com.wzu.codereviewplatform.repository.mapper.RepositoryMapper;
import com.wzu.codereviewplatform.repository.service.RepositoryService;
import com.wzu.codereviewplatform.risk.service.RiskService;
import com.wzu.codereviewplatform.sync.client.GitHubApiClient;
import com.wzu.codereviewplatform.sync.entity.CommitFileEntity;
import com.wzu.codereviewplatform.sync.entity.CommitRecordEntity;
import com.wzu.codereviewplatform.sync.entity.PullRequestEntity;
import com.wzu.codereviewplatform.sync.entity.ReviewRecordEntity;
import com.wzu.codereviewplatform.sync.entity.SyncTaskEntity;
import com.wzu.codereviewplatform.sync.entity.SyncTaskStatus;
import com.wzu.codereviewplatform.sync.entity.SyncTaskType;
import com.wzu.codereviewplatform.sync.mapper.CommitFileMapper;
import com.wzu.codereviewplatform.sync.mapper.CommitRecordMapper;
import com.wzu.codereviewplatform.sync.mapper.PullRequestMapper;
import com.wzu.codereviewplatform.sync.mapper.ReviewRecordMapper;
import com.wzu.codereviewplatform.sync.mapper.SyncTaskMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jgit.api.CloneCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.diff.Edit;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.treewalk.AbstractTreeIterator;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.eclipse.jgit.treewalk.EmptyTreeIterator;
import org.eclipse.jgit.util.io.DisabledOutputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;

@Slf4j
@Service
@RequiredArgsConstructor
public class GitSyncService {

    private final RepositoryMapper repositoryMapper;
    private final RepositoryService repositoryService;
    private final SyncTaskMapper syncTaskMapper;
    private final CommitRecordMapper commitRecordMapper;
    private final CommitFileMapper commitFileMapper;
    private final PullRequestMapper pullRequestMapper;
    private final ReviewRecordMapper reviewRecordMapper;
    private final GitHubApiClient gitHubApiClient;
    private final RiskService riskService;

    @Resource(name = "syncTaskExecutor")
    private Executor syncTaskExecutor;

    @Value("${app.git.workspace}")
    private String gitWorkspace;

    public SyncTaskEntity triggerSync(Long repoId, boolean forceFull) {
        RepositoryEntity repo = repositoryService.getEntity(repoId);
        SyncTaskEntity task = new SyncTaskEntity();
        task.setRepoId(repo.getId());
        task.setType(forceFull ? SyncTaskType.FULL.name() : SyncTaskType.INCREMENTAL.name());
        task.setStatus(SyncTaskStatus.PENDING.name());
        task.setMessage("任务已创建，等待执行");
        syncTaskMapper.insert(task);

        syncTaskExecutor.execute(() -> {
            try {
                executeSync(task.getId(), forceFull);
            } catch (Exception ex) {
                log.error("异步同步任务执行失败, taskId={}", task.getId(), ex);
            }
        });
        return syncTaskMapper.selectById(task.getId());
    }

    public SyncTaskEntity getTask(Long taskId) {
        SyncTaskEntity task = syncTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("同步任务不存在");
        }
        return task;
    }

    public void executeSync(Long taskId, boolean forceFull) {
        SyncTaskEntity task = getTask(taskId);
        RepositoryEntity repo = repositoryService.getEntity(task.getRepoId());
        task.setStatus(SyncTaskStatus.RUNNING.name());
        task.setStartedAt(LocalDateTime.now());
        task.setMessage("开始同步仓库数据");
        syncTaskMapper.updateById(task);
        try {
            File localDir = prepareLocalRepository(repo);
            syncCommits(repo, localDir, forceFull);
            syncPullRequestsAndReviews(repo);
            repo.setLastSyncedAt(LocalDateTime.now());
            repo.setLocalPath(localDir.getAbsolutePath());
            repositoryMapper.updateById(repo);

            riskService.refreshRisks(repo.getId());

            task.setStatus(SyncTaskStatus.SUCCESS.name());
            task.setEndedAt(LocalDateTime.now());
            task.setMessage("同步完成");
            syncTaskMapper.updateById(task);
        } catch (Exception ex) {
            log.error("仓库同步失败", ex);
            task.setStatus(SyncTaskStatus.FAILED.name());
            task.setEndedAt(LocalDateTime.now());
            task.setErrorMsg(ex.getMessage());
            task.setMessage("同步失败");
            syncTaskMapper.updateById(task);
        }
    }

    private File prepareLocalRepository(RepositoryEntity repo) throws Exception {
        if (RepositoryPlatform.LOCAL.name().equals(repo.getPlatform())) {
            File localRepo = new File(repo.getRepoUrl());
            if (!localRepo.exists() || !new File(localRepo, ".git").exists()) {
                throw new BusinessException("本地仓库不存在或已不是有效 Git 仓库");
            }
            return localRepo;
        }
        File workspace = new File(gitWorkspace);
        if (!workspace.exists() && !workspace.mkdirs()) {
            throw new BusinessException("无法创建 Git 工作目录");
        }
        File localDir = new File(workspace, repo.getOwner() + "_" + repo.getRepoName());
        String token = repositoryService.getPlainToken(repo);
        String remoteUrl = injectToken(repo.getRepoUrl(), token);
        if (!localDir.exists()) {
            cloneRepositoryWithFallback(remoteUrl, repo.getDefaultBranch(), localDir);
            return localDir;
        }
        try {
            try (Git git = Git.open(localDir)) {
                git.pull().call();
            }
        } catch (Exception ex) {
            log.warn("JGit pull 失败，回退到本地 git 命令: {}", ex.getMessage());
            runGitCommand(localDir.getParentFile(), "git", "-C", localDir.getAbsolutePath(), "pull");
        }
        return localDir;
    }

    private void cloneRepositoryWithFallback(String remoteUrl, String branch, File localDir) throws Exception {
        try {
            CloneCommand cloneCommand = Git.cloneRepository()
                    .setURI(remoteUrl)
                    .setDirectory(localDir)
                    .setBranch(branch);
            cloneCommand.call().close();
        } catch (Exception ex) {
            log.warn("JGit clone 失败，回退到本地 git 命令: {}", ex.getMessage());
            if (localDir.exists()) {
                deleteDirectory(localDir.toPath());
            }
            runGitCommand(localDir.getParentFile(), "git", "clone", "--branch", branch, remoteUrl, localDir.getAbsolutePath());
        }
    }

    private void syncCommits(RepositoryEntity repo, File localDir, boolean forceFull) throws Exception {
        Set<String> existingShas = new HashSet<>(commitRecordMapper.selectList(new LambdaQueryWrapper<CommitRecordEntity>()
                        .select(CommitRecordEntity::getSha)
                        .eq(CommitRecordEntity::getRepoId, repo.getId()))
                .stream()
                .map(CommitRecordEntity::getSha)
                .toList());

        try (Git git = Git.open(localDir)) {
            Iterable<RevCommit> iterable = git.log().setMaxCount(forceFull ? Integer.MAX_VALUE : 300).call();
            Repository jgitRepository = git.getRepository();
            for (RevCommit commit : iterable) {
                if (existingShas.contains(commit.getName())) {
                    continue;
                }
                List<CommitFileEntity> files = extractCommitFiles(repo.getId(), jgitRepository, commit);
                int additions = files.stream().mapToInt(file -> defaultValue(file.getAdditions())).sum();
                int deletions = files.stream().mapToInt(file -> defaultValue(file.getDeletions())).sum();

                CommitRecordEntity record = new CommitRecordEntity();
                record.setRepoId(repo.getId());
                record.setSha(commit.getName());
                record.setAuthorName(commit.getAuthorIdent().getName());
                record.setAuthorEmail(commit.getAuthorIdent().getEmailAddress());
                record.setAuthoredAt(LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(commit.getCommitTime()), ZoneId.systemDefault()));
                record.setMessage(commit.getShortMessage());
                record.setFilesChanged(files.size());
                record.setAdditions(additions);
                record.setDeletions(deletions);
                record.setBranchName(repo.getDefaultBranch());
                commitRecordMapper.insert(record);
                for (CommitFileEntity file : files) {
                    commitFileMapper.insert(file);
                }
            }
        }
    }

    private List<CommitFileEntity> extractCommitFiles(Long repoId, Repository repository, RevCommit commit) throws IOException {
        try (ObjectReader reader = repository.newObjectReader();
             DiffFormatter formatter = new DiffFormatter(DisabledOutputStream.INSTANCE);
             RevWalk walk = new RevWalk(repository)) {
            formatter.setRepository(repository);
            formatter.setDetectRenames(true);
            AbstractTreeIterator oldTree = new EmptyTreeIterator();
            if (commit.getParentCount() > 0) {
                RevCommit parent = walk.parseCommit(commit.getParent(0).getId());
                CanonicalTreeParser parentIter = new CanonicalTreeParser();
                parentIter.reset(reader, parent.getTree());
                oldTree = parentIter;
            }
            CanonicalTreeParser newTree = new CanonicalTreeParser();
            newTree.reset(reader, commit.getTree());
            List<DiffEntry> entries = formatter.scan(oldTree, newTree);
            List<CommitFileEntity> result = new ArrayList<>();
            for (DiffEntry entry : entries) {
                String path = entry.getNewPath().equals(DiffEntry.DEV_NULL) ? entry.getOldPath() : entry.getNewPath();
                int additions = 0;
                int deletions = 0;
                for (Edit edit : formatter.toFileHeader(entry).toEditList()) {
                    additions += edit.getEndB() - edit.getBeginB();
                    deletions += edit.getEndA() - edit.getBeginA();
                }
                CommitFileEntity file = new CommitFileEntity();
                file.setRepoId(repoId);
                file.setCommitSha(commit.getName());
                file.setFilePath(path);
                file.setDirPath(extractDir(path));
                file.setChangeType(entry.getChangeType().name());
                file.setAdditions(additions);
                file.setDeletions(deletions);
                result.add(file);
            }
            return result;
        }
    }

    private void syncPullRequestsAndReviews(RepositoryEntity repo) {
        if (RepositoryPlatform.LOCAL.name().equals(repo.getPlatform())) {
            pullRequestMapper.delete(new LambdaQueryWrapper<PullRequestEntity>().eq(PullRequestEntity::getRepoId, repo.getId()));
            reviewRecordMapper.delete(new LambdaQueryWrapper<ReviewRecordEntity>().eq(ReviewRecordEntity::getRepoId, repo.getId()));
            return;
        }
        String token = repositoryService.getPlainToken(repo);
        List<Map<String, Object>> pulls = gitHubApiClient.listPullRequests(repo.getOwner(), repo.getRepoName(), token);
        if (pulls == null) {
            return;
        }
        pullRequestMapper.delete(new LambdaQueryWrapper<PullRequestEntity>().eq(PullRequestEntity::getRepoId, repo.getId()));
        reviewRecordMapper.delete(new LambdaQueryWrapper<ReviewRecordEntity>().eq(ReviewRecordEntity::getRepoId, repo.getId()));
        for (Map<String, Object> pull : pulls) {
            PullRequestEntity pr = new PullRequestEntity();
            pr.setRepoId(repo.getId());
            pr.setPlatformPrId(castLong(pull.get("id")));
            pr.setPrNumber(castInteger(pull.get("number")));
            pr.setTitle((String) pull.get("title"));
            pr.setState((String) pull.get("state"));
            pr.setMergeCommitSha((String) pull.get("merge_commit_sha"));
            pr.setCommentsCount(castInteger(pull.get("comments")));
            pr.setCreatedAt(parseDateTime((String) pull.get("created_at")));
            pr.setMergedAt(parseDateTime((String) pull.get("merged_at")));
            Object user = pull.get("user");
            if (user instanceof Map<?, ?> userMap) {
                pr.setAuthor(String.valueOf(userMap.get("login")));
            }
            pullRequestMapper.insert(pr);

            List<Map<String, Object>> reviews = gitHubApiClient.listReviews(repo.getOwner(), repo.getRepoName(), pr.getPrNumber(), token);
            if (reviews == null) {
                continue;
            }
            for (Map<String, Object> review : reviews) {
                ReviewRecordEntity record = new ReviewRecordEntity();
                record.setRepoId(repo.getId());
                record.setPrNumber(pr.getPrNumber());
                record.setState((String) review.get("state"));
                record.setSubmittedAt(parseDateTime((String) review.get("submitted_at")));
                record.setCommentCount(0);
                Object reviewUser = review.get("user");
                if (reviewUser instanceof Map<?, ?> userMap) {
                    record.setReviewer(String.valueOf(userMap.get("login")));
                }
                reviewRecordMapper.insert(record);
            }
        }
    }

    private String injectToken(String repoUrl, String token) {
        if (token == null || token.isBlank() || !repoUrl.startsWith("https://")) {
            return repoUrl;
        }
        return repoUrl.replace("https://", "https://" + token + "@");
    }

    private String extractDir(String path) {
        if (path == null || !path.contains("/")) {
            return path;
        }
        return path.substring(0, path.indexOf('/'));
    }

    private Integer defaultValue(Integer value) {
        return value == null ? 0 : value;
    }

    private Integer castInteger(Object value) {
        if (value == null) {
            return 0;
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private Long castLong(Object value) {
        if (value == null) {
            return null;
        }
        return Long.parseLong(String.valueOf(value));
    }

    private LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDateTime.ofInstant(Instant.parse(value), ZoneId.systemDefault());
    }

    private void runGitCommand(File workingDirectory, String... command) {
        try {
            Process process = new ProcessBuilder(command)
                    .directory(workingDirectory)
                    .redirectErrorStream(true)
                    .start();
            String output = new String(process.getInputStream().readAllBytes());
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new BusinessException("git 命令执行失败: " + output);
            }
        } catch (IOException | InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BusinessException("git 命令执行异常: " + ex.getMessage());
        }
    }

    private void deleteDirectory(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        Files.walk(path)
                .sorted(Comparator.reverseOrder())
                .forEach(target -> {
                    try {
                        Files.deleteIfExists(target);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });
    }
}
