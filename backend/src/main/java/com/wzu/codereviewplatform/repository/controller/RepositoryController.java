package com.wzu.codereviewplatform.repository.controller;

import com.wzu.codereviewplatform.common.ApiResponse;
import com.wzu.codereviewplatform.repository.dto.RepositoryCreateRequest;
import com.wzu.codereviewplatform.repository.dto.RepositoryResponse;
import com.wzu.codereviewplatform.repository.service.RepositoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/repos")
@RequiredArgsConstructor
public class RepositoryController {

    private final RepositoryService repositoryService;

    @GetMapping
    public ApiResponse<List<RepositoryResponse>> list() {
        return ApiResponse.success(repositoryService.list());
    }

    @GetMapping("/{id}")
    public ApiResponse<RepositoryResponse> detail(@PathVariable Long id) {
        return ApiResponse.success(repositoryService.detail(id));
    }

    @PostMapping
    public ApiResponse<RepositoryResponse> create(@Valid @RequestBody RepositoryCreateRequest request) {
        return ApiResponse.success("仓库接入成功", repositoryService.create(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        repositoryService.delete(id);
        return ApiResponse.success("删除成功", null);
    }
}
