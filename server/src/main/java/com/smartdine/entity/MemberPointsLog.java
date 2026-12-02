package com.smartdine.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_points_log")
public class MemberPointsLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    /** 1: 获得积分, 2: 消费/扣除积分 */
    private Integer changeType;
    private BigDecimal points;
    private BigDecimal balanceAfter;
    private String sourceType;
    private Long sourceId;
    private String remark;
    private LocalDateTime createdAt;
}
