package com.wzu.codereviewplatform.analysis.controller;

import com.wzu.codereviewplatform.analysis.dto.ContributorResponse;
import com.wzu.codereviewplatform.analysis.dto.HotspotResponse;
import com.wzu.codereviewplatform.analysis.dto.OverviewResponse;
import com.wzu.codereviewplatform.analysis.dto.ReviewSummaryResponse;
import com.wzu.codereviewplatform.analysis.service.AnalysisService;
import com.wzu.codereviewplatform.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/repos/{repoId}")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @GetMapping("/overview")
    public ApiResponse<OverviewResponse> overview(@PathVariable Long repoId) {
        return ApiResponse.success(analysisService.getOverview(repoId));
    }

    @GetMapping("/contributors")
    public ApiResponse<List<ContributorResponse>> contributors(@PathVariable Long repoId) {
        return ApiResponse.success(analysisService.getContributors(repoId));
    }

    @GetMapping("/hotspots")
    public ApiResponse<List<HotspotResponse>> hotspots(@PathVariable Long repoId) {
        return ApiResponse.success(analysisService.getHotspots(repoId));
    }

    @GetMapping("/reviews")
    public ApiResponse<List<ReviewSummaryResponse>> reviews(@PathVariable Long repoId) {
        return ApiResponse.success(analysisService.getReviews(repoId));
    }
}
