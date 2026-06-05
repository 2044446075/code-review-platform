package com.wzu.codereviewplatform.sync.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wzu.codereviewplatform.sync.entity.ReviewRecordEntity;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReviewRecordMapper extends BaseMapper<ReviewRecordEntity> {
}
