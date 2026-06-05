package com.wzu.codereviewplatform.sync.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("commit_file")
public class CommitFileEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("repo_id")
    private Long repoId;

    @TableField("commit_sha")
    private String commitSha;

    @TableField("file_path")
    private String filePath;

    @TableField("dir_path")
    private String dirPath;

    @TableField("change_type")
    private String changeType;

    private Integer additions;

    private Integer deletions;
}
