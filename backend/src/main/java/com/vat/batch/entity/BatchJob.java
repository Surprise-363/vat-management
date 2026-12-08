package com.vat.batch.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("batch_job")
public class BatchJob {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String jobCode;
    private String jobName;
    private String jobGroup;
    private String cronExpr;
    private Integer enabled;
    private String status;
    private LocalDateTime lastRunTime;
    private LocalDateTime nextRunTime;
    private String lastResult;
    private String lastMessage;
    private String paramsJson;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}