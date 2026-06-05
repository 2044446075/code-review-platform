package com.wzu.codereviewplatform.sync.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pull_request")
public class PullRequestEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("repo_id")
    private Long repoId;

    @TableField("platform_pr_id")
    private Long platformPrId;

    @TableField("pr_number")
    private Integer prNumber;

    private String title;

    private String author;

    private String state;

    @TableField("merged_at")
    private LocalDateTime mergedAt;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("merge_commit_sha")
    private String mergeCommitSha;

    @TableField("comments_count")
    private Integer commentsCount;
}
