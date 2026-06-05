package com.wzu.codereviewplatform.risk.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("risk_event")
public class RiskEventEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("repo_id")
    private Long repoId;

    @TableField("target_type")
    private String targetType;

    @TableField("target_id")
    private String targetId;

    @TableField("risk_type")
    private String riskType;

    private Integer score;

    private String level;

    private String reason;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
