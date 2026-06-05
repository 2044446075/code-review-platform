package com.wzu.codereviewplatform.analysis.dto;

public record ContributorResponse(
        String author,
        long commitCount,
        int additions,
        int deletions,
        long activeDays,
        long reviewCount
) {
}
