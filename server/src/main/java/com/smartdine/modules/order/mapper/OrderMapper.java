package com.smartdine.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartdine.entity.Order;
import com.smartdine.modules.admin.dto.AdminDtos.SalesPointVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /** 按天统计已支付/完成订单的销售额与订单量（管理端销售趋势图） */
    @Select("SELECT DATE(created_at) AS day, SUM(total_amount) AS sales, COUNT(*) AS orderCount " +
            "FROM orders " +
            "WHERE status IN (1, 2, 3) AND DATE(created_at) BETWEEN #{from} AND #{to} " +
            "GROUP BY DATE(created_at) ORDER BY day")
    List<SalesPointVO> dailySales(@Param("from") String from, @Param("to") String to);

    /** 某日已支付订单总额 */
    @Select("SELECT IFNULL(SUM(total_amount), 0) FROM orders " +
            "WHERE status IN (1, 2, 3) AND DATE(created_at) = #{day}")
    BigDecimal sumPaidAmount(@Param("day") String day);
}
