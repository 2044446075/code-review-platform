package com.wzu.codereviewplatform.report.controller;

import com.wzu.codereviewplatform.common.ApiResponse;
import com.wzu.codereviewplatform.report.dto.WeeklyReportRequest;
import com.wzu.codereviewplatform.report.entity.ReportSnapshotEntity;
import com.wzu.codereviewplatform.report.service.AiReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/repos/{repoId}/reports")
@RequiredArgsConstructor
public class ReportController {

    private final AiReportService aiReportService;

    @PostMapping("/weekly")
    public ApiResponse<ReportSnapshotEntity> generateWeekly(@PathVariable Long repoId,
                                                            @Valid @RequestBody WeeklyReportRequest request) {
        return ApiResponse.success("周报生成成功", aiReportService.generateWeeklyReport(repoId, request));
    }

    @GetMapping
    public ApiResponse<List<ReportSnapshotEntity>> list(@PathVariable Long repoId) {
        return ApiResponse.success(aiReportService.listReports(repoId));
    }
}
