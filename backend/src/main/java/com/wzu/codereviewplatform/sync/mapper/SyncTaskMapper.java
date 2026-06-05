package com.wzu.codereviewplatform.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzu.codereviewplatform.sync.entity.SyncTaskEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SyncTaskMapper extends BaseMapper<SyncTaskEntity> {
}
