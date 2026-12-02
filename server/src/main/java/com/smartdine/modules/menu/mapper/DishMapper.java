package com.smartdine.modules.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartdine.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    /**
     * 条件更新扣库存（乐观锁思想）：
     * 仅当 stock >= quantity 时扣减，返回影响行数；0 表示库存不足或并发冲突。
     */
    @Update("UPDATE dishes SET stock = stock - #{quantity}, updated_at = NOW() " +
            "WHERE id = #{dishId} AND stock >= #{quantity}")
    int deductStock(@Param("dishId") Long dishId, @Param("quantity") Integer quantity);
}
