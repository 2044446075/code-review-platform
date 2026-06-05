package com.wzu.codereviewplatform.sync.controller;

import com.wzu.codereviewplatform.common.ApiResponse;
import com.wzu.codereviewplatform.sync.entity.SyncTaskEntity;
import com.wzu.codereviewplatform.sync.service.GitSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SyncController {

    private final GitSyncService gitSyncService;

    @PostMapping("/api/repos/{repoId}/sync")
    public ApiResponse<SyncTaskEntity> triggerSync(@PathVariable Long repoId,
                                                   @RequestParam(defaultValue = "false") boolean forceFull) {
        return ApiResponse.success("同步任务已启动", gitSyncService.triggerSync(repoId, forceFull));
    }

    @GetMapping("/api/tasks/{taskId}")
    public ApiResponse<SyncTaskEntity> getTask(@PathVariable Long taskId) {
        return ApiResponse.success(gitSyncService.getTask(taskId));
    }
}
