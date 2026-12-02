package com.smartdine.modules.admin.dto;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Range;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class AdminDtos {

    public record AdminLoginReq(@NotBlank String username, @NotBlank String password) {}

    public record LoginResp(String token, Long adminId, String username) {}

    public record DishSaveReq(
            Long id,
            @NotNull Integer categoryId,
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String description,
            @NotNull @DecimalMin("0.01") BigDecimal price,
            @Size(max = 255) String imageUrl,
            @Min(0) Integer stock,
            @Range(min = 0, max = 1) Integer status) {}

    public record CategorySaveReq(
            Integer id,
            @NotBlank @Size(max = 50) String name,
            Integer sortOrder) {}

    public record AdminOrderVO(Long id, String orderNo, Long userId, BigDecimal totalAmount,
                               Integer status, LocalDateTime createdAt) {}

    public record StatusUpdateReq(@NotNull @Range(min = 2, max = 3) Integer status) {}

    public record SalesPointVO(String day, BigDecimal sales, Long orderCount) {}

    public record TopDishVO(Long dishId, String dishName, Long totalQuantity, BigDecimal sales) {}

    public record SummaryVO(BigDecimal todaySales, Long totalOrders, Long pendingOrders, Long memberCount) {}

    private AdminDtos() {}
}
