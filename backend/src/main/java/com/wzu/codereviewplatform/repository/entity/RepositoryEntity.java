package com.wzu.codereviewplatform.repository.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repository")
public class RepositoryEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String platform;

    private String owner;

    @TableField("repo_name")
    private String repoName;

    @TableField("repo_url")
    private String repoUrl;

    @TableField("token_cipher")
    private String tokenCipher;

    @TableField("default_branch")
    private String defaultBranch;

    @TableField("sync_strategy")
    private String syncStrategy;

    private Integer active;

    @TableField("last_synced_at")
    private LocalDateTime lastSyncedAt;

    @TableField("local_path")
    private String localPath;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    @TableLogic
    private Integer deleted;
}
