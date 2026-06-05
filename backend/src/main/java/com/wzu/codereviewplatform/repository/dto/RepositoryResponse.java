package com.wzu.codereviewplatform.repository.dto;

import java.time.LocalDateTime;

public record RepositoryResponse(
        Long id,
        String name,
        String platform,
        String owner,
        String repoName,
        String repoUrl,
        String defaultBranch,
        Integer active,
        LocalDateTime lastSyncedAt
) {
}
