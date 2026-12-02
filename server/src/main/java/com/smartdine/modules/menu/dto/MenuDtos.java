package com.smartdine.modules.menu.dto;

import com.smartdine.entity.Dish;

import java.math.BigDecimal;

public final class MenuDtos {

    public record DishVO(Long id, Integer categoryId, String name, String description,
                         BigDecimal price, String imageUrl, Integer stock) {

        public static DishVO of(Dish d) {
            return new DishVO(d.getId(), d.getCategoryId(), d.getName(), d.getDescription(),
                    d.getPrice(), d.getImageUrl(), d.getStock());
        }
    }

    private MenuDtos() {}
}
