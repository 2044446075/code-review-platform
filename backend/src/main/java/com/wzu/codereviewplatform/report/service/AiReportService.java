package com.wzu.codereviewplatform.report.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wzu.codereviewplatform.analysis.dto.ContributorResponse;
import com.wzu.codereviewplatform.analysis.dto.HotspotResponse;
import com.wzu.codereviewplatform.analysis.dto.OverviewResponse;
import com.wzu.codereviewplatform.analysis.service.AnalysisService;
import com.wzu.codereviewplatform.report.dto.WeeklyReportRequest;
import com.wzu.codereviewplatform.report.entity.ReportSnapshotEntity;
import com.wzu.codereviewplatform.report.entity.ReportType;
import com.wzu.codereviewplatform.report.mapper.ReportSnapshotMapper;
import com.wzu.codereviewplatform.risk.entity.RiskEventEntity;
import com.wzu.codereviewplatform.risk.service.RiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiReportService {

    private final AnalysisService analysisService;
    private final RiskService riskService;
    private final ReportSnapshotMapper reportSnapshotMapper;
    private final ObjectMapper objectMapper;

    @Value("${app.ai.enabled:false}")
    private boolean aiEnabled;

    @Value("${app.ai.base-url}")
    private String aiBaseUrl;

    @Value("${app.ai.api-key:}")
    private String aiApiKey;

    @Value("${app.ai.model}")
    private String aiModel;

    public ReportSnapshotEntity generateWeeklyReport(Long repoId, WeeklyReportRequest request) {
        OverviewResponse overview = analysisService.getOverview(repoId);
        List<ContributorResponse> contributors = analysisService.getContributors(repoId).stream().limit(5).toList();
        List<HotspotResponse> hotspots = analysisService.getHotspots(repoId).stream().limit(5).toList();
        List<RiskEventEntity> risks = riskService.listByRepo(repoId).stream().limit(10).toList();

        Map<String, Object> input = new HashMap<>();
        input.put("overview", overview);
        input.put("contributors", contributors);
        input.put("hotspots", hotspots);
        input.put("risks", risks);

        String markdown = aiEnabled && StringUtils.hasText(aiApiKey)
                ? tryGenerateByAi(input)
                : localMarkdown(overview, contributors, hotspots, risks, request);

        ReportSnapshotEntity snapshot = new ReportSnapshotEntity();
        snapshot.setRepoId(repoId);
        snapshot.setReportType(ReportType.WEEKLY.name());
        snapshot.setPeriodStart(request.periodStart());
        snapshot.setPeriodEnd(request.periodEnd());
        snapshot.setInputJson(toJson(input));
        snapshot.setOutputMarkdown(markdown);
        snapshot.setCreatedAt(LocalDateTime.now());
        reportSnapshotMapper.insert(snapshot);
        return snapshot;
    }

    public List<ReportSnapshotEntity> listReports(Long repoId) {
        return reportSnapshotMapper.selectList(new LambdaQueryWrapper<ReportSnapshotEntity>()
                .eq(ReportSnapshotEntity::getRepoId, repoId)
                .orderByDesc(ReportSnapshotEntity::getCreatedAt));
    }

    private String tryGenerateByAi(Map<String, Object> input) {
        try {
            RestClient client = RestClient.builder().baseUrl(aiBaseUrl).build();
            Map<String, Object> payload = Map.of(
                    "model", aiModel,
                    "messages", List.of(
                            Map.of("role", "system", "content", "你是团队代码复盘助手，请输出中文 Markdown 周报。"),
                            Map.of("role", "user", "content", "请基于以下结构化 JSON 生成团队周报，包含整体概况、热点模块、风险事件、建议动作：\n" + toJson(input))
                    )
            );
            Map<?, ?> response = client.post()
                    .uri("/v1/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + aiApiKey)
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .body(payload)
                    .retrieve()
                    .body(Map.class);
            if (response != null && response.get("choices") instanceof List<?> choices && !choices.isEmpty()) {
                Object first = choices.get(0);
                if (first instanceof Map<?, ?> choice && choice.get("message") instanceof Map<?, ?> message) {
                    return String.valueOf(message.get("content"));
                }
            }
        } catch (Exception ignored) {
        }
        return localMarkdown(
                (OverviewResponse) input.get("overview"),
                (List<ContributorResponse>) input.get("contributors"),
                (List<HotspotResponse>) input.get("hotspots"),
                (List<RiskEventEntity>) input.get("risks"),
                new WeeklyReportRequest(LocalDateTime.now().toLocalDate().minusDays(7), LocalDateTime.now().toLocalDate())
        );
    }

    private String localMarkdown(OverviewResponse overview,
                                 List<ContributorResponse> contributors,
                                 List<HotspotResponse> hotspots,
                                 List<RiskEventEntity> risks,
                                 WeeklyReportRequest request) {
        StringBuilder builder = new StringBuilder();
        builder.append("# 团队代码周报\n\n");
        builder.append("- 统计周期：").append(request.periodStart()).append(" ~ ").append(request.periodEnd()).append("\n");
        builder.append("- 提交总数：").append(overview.totalCommits()).append("\n");
        builder.append("- 活跃成员：").append(overview.activeContributors()).append("\n");
        builder.append("- 风险事件：").append(overview.totalRisks()).append("\n\n");

        builder.append("## 整体概况\n");
        builder.append("本周期仓库累计 ").append(overview.totalCommits()).append(" 次提交，涉及 ")
                .append(overview.activeContributors()).append(" 名活跃成员，形成 ")
                .append(overview.totalRisks()).append(" 条风险提示。\n\n");

        builder.append("## 热点模块\n");
        hotspots.forEach(item -> builder.append("- ").append(item.module()).append("：")
                .append(item.commitCount()).append(" 次变更，+")
                .append(item.additions()).append("/-").append(item.deletions()).append("\n"));
        builder.append("\n## 核心贡献者\n");
        contributors.forEach(item -> builder.append("- ").append(item.author()).append("：")
                .append(item.commitCount()).append(" 次提交，+")
                .append(item.additions()).append("/-").append(item.deletions()).append("\n"));
        builder.append("\n## 风险事件\n");
        if (risks.isEmpty()) {
            builder.append("- 本周期未发现显著风险事件。\n");
        } else {
            risks.forEach(item -> builder.append("- [").append(item.getLevel()).append("] ")
                    .append(item.getTargetType()).append(" ").append(item.getTargetId())
                    .append("：").append(item.getReason()).append("\n"));
        }
        builder.append("\n## 建议动作\n");
        builder.append("- 优先复核高风险提交与低评审覆盖 PR。\n");
        builder.append("- 对热点模块补充测试与代码评审规则。\n");
        builder.append("- 对深夜与超大提交进行进一步过程约束。\n");
        return builder.toString();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return "{}";
        }
    }
}
