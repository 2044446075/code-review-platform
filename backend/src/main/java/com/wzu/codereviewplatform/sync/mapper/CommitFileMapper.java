package com.wzu.codereviewplatform.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzu.codereviewplatform.sync.entity.CommitFileEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommitFileMapper extends BaseMapper<CommitFileEntity> {
}
