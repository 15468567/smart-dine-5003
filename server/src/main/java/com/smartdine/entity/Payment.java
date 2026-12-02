package com.smartdine.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payments")
public class Payment {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String payNo;
    private BigDecimal amount;
    private String channel;
    /** 0: 待支付, 1: 成功, 2: 失败 */
    private Integer status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
