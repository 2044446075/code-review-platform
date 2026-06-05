package com.wzu.codereviewplatform.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzu.codereviewplatform.sync.entity.PullRequestEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PullRequestMapper extends BaseMapper<PullRequestEntity> {
}
