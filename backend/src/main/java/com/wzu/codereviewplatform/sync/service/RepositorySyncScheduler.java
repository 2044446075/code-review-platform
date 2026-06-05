package com.wzu.codereviewplatform.sync.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wzu.codereviewplatform.repository.entity.RepositoryEntity;
import com.wzu.codereviewplatform.repository.mapper.RepositoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RepositorySyncScheduler {

    private final RepositoryMapper repositoryMapper;
    private final GitSyncService gitSyncService;

    @Scheduled(cron = "${app.git.sync-cron}")
    public void scheduleSync() {
        repositoryMapper.selectList(new LambdaQueryWrapper<RepositoryEntity>()
                        .eq(RepositoryEntity::getActive, 1))
                .forEach(repo -> gitSyncService.triggerSync(repo.getId(), false));
    }
}
