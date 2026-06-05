package com.wzu.codereviewplatform.risk.controller;

import com.wzu.codereviewplatform.common.ApiResponse;
import com.wzu.codereviewplatform.risk.entity.RiskEventEntity;
import com.wzu.codereviewplatform.risk.service.RiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/repos/{repoId}/risks")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @GetMapping
    public ApiResponse<List<RiskEventEntity>> list(@PathVariable Long repoId) {
        return ApiResponse.success(riskService.listByRepo(repoId));
    }
}
