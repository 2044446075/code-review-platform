package com.wzu.codereviewplatform.report.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record WeeklyReportRequest(
        @NotNull(message = "开始日期不能为空")
        LocalDate periodStart,
        @NotNull(message = "结束日期不能为空")
        LocalDate periodEnd
) {
}
