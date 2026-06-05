package com.wzu.codereviewplatform.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzu.codereviewplatform.sync.entity.CommitRecordEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommitRecordMapper extends BaseMapper<CommitRecordEntity> {
}
