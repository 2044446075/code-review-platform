package com.wzu.codereviewplatform.repository.dto;

import jakarta.validation.constraints.NotBlank;

public record RepositoryCreateRequest(
        @NotBlank(message = "仓库名称不能为空")
        String name,
        @NotBlank(message = "仓库地址不能为空")
        String repoUrl,
        String token,
        String defaultBranch,
        String platform
) {
}
