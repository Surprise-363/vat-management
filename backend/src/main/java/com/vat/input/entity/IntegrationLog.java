package com.vat.input.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("integration_log")
public class IntegrationLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String channel;
    private String direction;
    private String action;
    private String sourceSystem;
    private String externalId;
    private String idempotencyKey;
    private String requestBody;
    private String responseBody;
    private String status;
    private String errorMsg;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}