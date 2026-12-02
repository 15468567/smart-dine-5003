package com.smartdine.modules.order.dto;

import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class OrderDtos {

    public record CreateOrderReq(@Size(max = 255) String remark) {}

    public record OrderItemVO(Long dishId, String dishName, BigDecimal dishPrice,
                              Integer quantity, String specInfo) {}

    public record OrderDetailVO(Long id, String orderNo, BigDecimal totalAmount,
                                Integer status, BigDecimal pointsEarned, String remark,
                                LocalDateTime paidAt, LocalDateTime createdAt,
                                List<OrderItemVO> items) {}

    private OrderDtos() {}
}
