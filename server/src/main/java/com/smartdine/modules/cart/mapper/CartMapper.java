package com.smartdine.modules.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartdine.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CartMapper extends BaseMapper<CartItem> {
}
