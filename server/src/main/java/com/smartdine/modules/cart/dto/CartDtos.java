package com.smartdine.modules.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public final class CartDtos {

    public record AddItemReq(
            @NotNull Long dishId,
            @NotNull @Min(1) @Max(99) Integer quantity,
            String specInfo) {}

    public record UpdateItemReq(
            @Min(1) @Max(99) Integer quantity,
            String specInfo) {}

    public record CartItemVO(Long id, Long dishId, String dishName, BigDecimal price,
                             String imageUrl, Integer quantity, String specInfo,
                             Boolean onSale, Integer stock) {}

    private CartDtos() {}
}
