package com.wzu.codereviewplatform.sync.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("commit_record")
public class CommitRecordEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("repo_id")
    private Long repoId;

    private String sha;

    @TableField("author_name")
    private String authorName;

    @TableField("author_email")
    private String authorEmail;

    @TableField("authored_at")
    private LocalDateTime authoredAt;

    private String message;

    @TableField("files_changed")
    private Integer filesChanged;

    private Integer additions;

    private Integer deletions;

    @TableField("branch_name")
    private String branchName;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
