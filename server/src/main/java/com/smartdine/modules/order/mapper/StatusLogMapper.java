package com.smartdine.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smartdine.entity.OrderStatusLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StatusLogMapper extends BaseMapper<OrderStatusLog> {
}
