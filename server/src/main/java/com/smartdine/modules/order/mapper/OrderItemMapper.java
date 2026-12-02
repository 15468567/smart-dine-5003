package com.smartdine.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartdine.entity.OrderItem;
import com.smartdine.modules.admin.dto.AdminDtos.TopDishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    /** 热销菜品排行：按下单时间范围统计销量与销售额 */
    @Select("SELECT oi.dish_id AS dishId, oi.dish_name AS dishName, " +
            "SUM(oi.quantity) AS totalQuantity, SUM(oi.dish_price * oi.quantity) AS sales " +
            "FROM order_items oi JOIN orders o ON oi.order_id = o.id " +
            "WHERE o.status IN (1, 2, 3) AND DATE(o.created_at) BETWEEN #{from} AND #{to} " +
            "GROUP BY oi.dish_id, oi.dish_name " +
            "ORDER BY totalQuantity DESC LIMIT #{limit}")
    List<TopDishVO> topDishes(@Param("from") String from, @Param("to") String to,
                              @Param("limit") int limit);
}
