package com.wzu.codereviewplatform.analysis.dto;

import java.util.List;

public record OverviewResponse(
        long totalCommits,
        long totalPullRequests,
        long totalRisks,
        long activeContributors,
        List<TrendPoint> commitTrend,
        List<TrendPoint> activeHours
) {
}
