package com.wzu.codereviewplatform.analysis.dto;

public record HotspotResponse(
        String module,
        long commitCount,
        int additions,
        int deletions
) {
}
