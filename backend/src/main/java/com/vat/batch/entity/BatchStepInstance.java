package com.vat.batch.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("batch_step_instance")
public class BatchStepInstance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long instanceId;
    private String stepCode;
    private String stepName;
    private String status;
    private Integer readCount;
    private Integer writeCount;
    private Integer skipCount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String message;
}