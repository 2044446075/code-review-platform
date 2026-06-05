package com.wzu.codereviewplatform.analysis.dto;

public record ReviewSummaryResponse(
        String reviewer,
        long reviewCount,
        long participatedPullRequests,
        int commentCount
) {
}
