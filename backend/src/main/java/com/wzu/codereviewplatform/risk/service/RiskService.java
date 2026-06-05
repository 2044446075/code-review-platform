package com.wzu.codereviewplatform.risk.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzu.codereviewplatform.risk.entity.RiskEventEntity;
import com.wzu.codereviewplatform.risk.entity.RiskLevel;
import com.wzu.codereviewplatform.risk.mapper.RiskEventMapper;
import com.wzu.codereviewplatform.sync.entity.CommitFileEntity;
import com.wzu.codereviewplatform.sync.entity.CommitRecordEntity;
import com.wzu.codereviewplatform.sync.entity.PullRequestEntity;
import com.wzu.codereviewplatform.sync.entity.ReviewRecordEntity;
import com.wzu.codereviewplatform.sync.mapper.CommitFileMapper;
import com.wzu.codereviewplatform.sync.mapper.CommitRecordMapper;
import com.wzu.codereviewplatform.sync.mapper.PullRequestMapper;
import com.wzu.codereviewplatform.sync.mapper.ReviewRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RiskService {

    private static final Pattern TEST_PATTERN = Pattern.compile("(^|/)(test|tests|__tests__|spec)(/|$)", Pattern.CASE_INSENSITIVE);

    private final CommitRecordMapper commitRecordMapper;
    private final CommitFileMapper commitFileMapper;
    private final PullRequestMapper pullRequestMapper;
    private final ReviewRecordMapper reviewRecordMapper;
    private final RiskEventMapper riskEventMapper;

    @Transactional
    public void refreshRisks(Long repoId) {
        riskEventMapper.delete(new LambdaQueryWrapper<RiskEventEntity>().eq(RiskEventEntity::getRepoId, repoId));
        List<CommitRecordEntity> commits = commitRecordMapper.selectList(new LambdaQueryWrapper<CommitRecordEntity>()
                .eq(CommitRecordEntity::getRepoId, repoId));
        for (CommitRecordEntity commit : commits) {
            List<CommitFileEntity> files = commitFileMapper.selectList(new LambdaQueryWrapper<CommitFileEntity>()
                    .eq(CommitFileEntity::getRepoId, repoId)
                    .eq(CommitFileEntity::getCommitSha, commit.getSha()));
            int score = 0;
            StringBuilder reason = new StringBuilder();

            if ((commit.getAdditions() + commit.getDeletions()) > 500 || commit.getFilesChanged() > 20) {
                score += 30;
                reason.append("超大提交；");
            }
            if (commit.getAuthoredAt().getHour() < 6) {
                score += 10;
                reason.append("深夜提交；");
            }
            boolean touchesCore = files.stream().anyMatch(file -> {
                String dir = file.getDirPath();
                return dir != null && (dir.contains("src") || dir.contains("core") || dir.contains("service"));
            });
            if (touchesCore) {
                score += 20;
                reason.append("核心目录改动；");
            }
            boolean hasBusinessChange = files.stream().anyMatch(file -> file.getFilePath() != null && file.getFilePath().matches(".*\\.(java|ts|js|vue)$"));
            boolean hasTestChange = files.stream().anyMatch(file -> file.getFilePath() != null && TEST_PATTERN.matcher(file.getFilePath()).find());
            if (hasBusinessChange && !hasTestChange) {
                score += 15;
                reason.append("无测试变更；");
            }
            Set<String> topDirs = new HashSet<>();
            files.stream().map(CommitFileEntity::getDirPath).filter(dir -> dir != null && !dir.isBlank()).forEach(topDirs::add);
            if (topDirs.size() >= 3) {
                score += 10;
                reason.append("跨模块变更；");
            }
            if (score > 0) {
                RiskEventEntity event = new RiskEventEntity();
                event.setRepoId(repoId);
                event.setTargetType("COMMIT");
                event.setTargetId(commit.getSha());
                event.setRiskType("COMMIT_RISK");
                event.setScore(score);
                event.setLevel(resolveLevel(score).name());
                event.setReason(reason.toString());
                event.setCreatedAt(LocalDateTime.now());
                riskEventMapper.insert(event);
            }
        }

        List<PullRequestEntity> pulls = pullRequestMapper.selectList(new LambdaQueryWrapper<PullRequestEntity>()
                .eq(PullRequestEntity::getRepoId, repoId));
        for (PullRequestEntity pr : pulls) {
            List<ReviewRecordEntity> reviews = reviewRecordMapper.selectList(new LambdaQueryWrapper<ReviewRecordEntity>()
                    .eq(ReviewRecordEntity::getRepoId, repoId)
                    .eq(ReviewRecordEntity::getPrNumber, pr.getPrNumber()));
            if (reviews.isEmpty()) {
                RiskEventEntity event = new RiskEventEntity();
                event.setRepoId(repoId);
                event.setTargetType("PULL_REQUEST");
                event.setTargetId(String.valueOf(pr.getPrNumber()));
                event.setRiskType("LOW_REVIEW_COVERAGE");
                event.setScore(15);
                event.setLevel(resolveLevel(15).name());
                event.setReason("PR 缺少有效评审记录；");
                event.setCreatedAt(LocalDateTime.now());
                riskEventMapper.insert(event);
            }
        }
    }

    public List<RiskEventEntity> listByRepo(Long repoId) {
        return riskEventMapper.selectList(new LambdaQueryWrapper<RiskEventEntity>()
                .eq(RiskEventEntity::getRepoId, repoId)
                .orderByDesc(RiskEventEntity::getScore)
                .orderByDesc(RiskEventEntity::getCreatedAt));
    }

    private RiskLevel resolveLevel(int score) {
        if (score >= 80) {
            return RiskLevel.CRITICAL;
        }
        if (score >= 50) {
            return RiskLevel.HIGH;
        }
        if (score >= 25) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }
}
