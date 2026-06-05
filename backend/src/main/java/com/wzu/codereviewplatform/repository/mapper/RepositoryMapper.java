package com.wzu.codereviewplatform.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzu.codereviewplatform.repository.entity.RepositoryEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RepositoryMapper extends BaseMapper<RepositoryEntity> {
}
