package com.wzu.codereviewplatform.sync.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review_record")
public class ReviewRecordEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("repo_id")
    private Long repoId;

    @TableField("pr_number")
    private Integer prNumber;

    private String reviewer;

    private String state;

    @TableField("submitted_at")
    private LocalDateTime submittedAt;

    @TableField("comment_count")
    private Integer commentCount;
}
