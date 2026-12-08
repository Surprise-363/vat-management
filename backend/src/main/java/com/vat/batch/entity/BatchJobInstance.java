package com.vat.batch.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("batch_job_instance")
public class BatchJobInstance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long jobId;
    private String jobCode;
    private String batchNo;
    private String triggerType;
    private String status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long durationMs;
    private Integer totalCount;
    private Integer successCount;
    private Integer failCount;
    private String message;
    private String paramsJson;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}