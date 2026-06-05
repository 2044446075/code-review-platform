package com.wzu.codereviewplatform.repository.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzu.codereviewplatform.common.BusinessException;
import com.wzu.codereviewplatform.common.CryptoUtils;
import com.wzu.codereviewplatform.repository.dto.RepositoryCreateRequest;
import com.wzu.codereviewplatform.repository.dto.RepositoryResponse;
import com.wzu.codereviewplatform.repository.entity.RepositoryEntity;
import com.wzu.codereviewplatform.repository.entity.RepositoryPlatform;
import com.wzu.codereviewplatform.repository.mapper.RepositoryMapper;
import com.wzu.codereviewplatform.sync.client.GitHubApiClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.File;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class RepositoryService {

    private static final Pattern GITHUB_PATTERN =
            Pattern.compile("github\\.com[:/](?<owner>[^/]+)/(?<repo>[^/.]+)(?:\\.git)?/?$");

    private final RepositoryMapper repositoryMapper;
    private final CryptoUtils cryptoUtils;
    private final GitHubApiClient gitHubApiClient;

    @Transactional
    public RepositoryResponse create(RepositoryCreateRequest request) {
        Long exists = repositoryMapper.selectCount(new LambdaQueryWrapper<RepositoryEntity>()
                .eq(RepositoryEntity::getRepoUrl, request.repoUrl()));
        if (exists != null && exists > 0) {
            throw new BusinessException("该仓库已接入");
        }

        String platform = resolvePlatform(request.platform(), request.repoUrl());
        RepositoryEntity entity = new RepositoryEntity();
        entity.setName(request.name());
        entity.setRepoUrl(request.repoUrl());
        entity.setDefaultBranch(StringUtils.hasText(request.defaultBranch()) ? request.defaultBranch() : "main");
        entity.setSyncStrategy("MANUAL_AND_SCHEDULED");
        entity.setActive(1);
        if (RepositoryPlatform.GITHUB.name().equals(platform)) {
            Matcher matcher = GITHUB_PATTERN.matcher(request.repoUrl());
            if (!matcher.find()) {
                throw new BusinessException("GitHub 仓库地址格式不正确");
            }
            String owner = matcher.group("owner");
            String repoName = matcher.group("repo");
            gitHubApiClient.verifyRepository(owner, repoName, request.token());
            entity.setPlatform(RepositoryPlatform.GITHUB.name());
            entity.setOwner(owner);
            entity.setRepoName(repoName);
            entity.setTokenCipher(cryptoUtils.encrypt(request.token()));
        } else {
            File repoDir = new File(request.repoUrl());
            if (!repoDir.exists() || !repoDir.isDirectory()) {
                throw new BusinessException("本地仓库目录不存在");
            }
            File gitDir = new File(repoDir, ".git");
            if (!gitDir.exists()) {
                throw new BusinessException("指定目录不是 Git 仓库");
            }
            entity.setPlatform(RepositoryPlatform.LOCAL.name());
            entity.setOwner("local");
            entity.setRepoName(repoDir.getName());
            entity.setTokenCipher("");
            entity.setLocalPath(repoDir.getAbsolutePath());
        }
        repositoryMapper.insert(entity);
        return toResponse(entity);
    }

    public List<RepositoryResponse> list() {
        return repositoryMapper.selectList(new LambdaQueryWrapper<RepositoryEntity>()
                        .orderByDesc(RepositoryEntity::getId))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public RepositoryResponse detail(Long id) {
        return toResponse(getEntity(id));
    }

    public RepositoryEntity getEntity(Long id) {
        RepositoryEntity entity = repositoryMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("仓库不存在");
        }
        return entity;
    }

    public String getPlainToken(RepositoryEntity repositoryEntity) {
        return cryptoUtils.decrypt(repositoryEntity.getTokenCipher());
    }

    private String resolvePlatform(String platform, String repoUrl) {
        if (StringUtils.hasText(platform)) {
            return platform.trim().toUpperCase();
        }
        return repoUrl.contains("github.com") ? RepositoryPlatform.GITHUB.name() : RepositoryPlatform.LOCAL.name();
    }

    @Transactional
    public void delete(Long id) {
        RepositoryEntity entity = getEntity(id);
        repositoryMapper.deleteById(entity.getId());
    }

    private RepositoryResponse toResponse(RepositoryEntity entity) {
        return new RepositoryResponse(
                entity.getId(),
                entity.getName(),
                entity.getPlatform(),
                entity.getOwner(),
                entity.getRepoName(),
                entity.getRepoUrl(),
                entity.getDefaultBranch(),
                entity.getActive(),
                entity.getLastSyncedAt()
        );
    }
}
