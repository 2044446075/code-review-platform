package com.wzu.codereviewplatform.report.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("report_snapshot")
public class ReportSnapshotEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("repo_id")
    private Long repoId;

    @TableField("report_type")
    private String reportType;

    @TableField("period_start")
    private LocalDate periodStart;

    @TableField("period_end")
    private LocalDate periodEnd;

    @TableField("input_json")
    private String inputJson;

    @TableField("output_markdown")
    private String outputMarkdown;

    @TableField("created_at")
    private LocalDateTime createdAt;
}
