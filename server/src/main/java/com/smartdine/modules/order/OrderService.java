package com.smartdine.modules.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartdine.common.BizException;
import com.smartdine.entity.*;
import com.smartdine.modules.cart.mapper.CartMapper;
import com.smartdine.modules.menu.mapper.DishMapper;
import com.smartdine.modules.order.dto.OrderDtos.CreateOrderReq;
import com.smartdine.modules.order.dto.OrderDtos.OrderDetailVO;
import com.smartdine.modules.order.dto.OrderDtos.OrderItemVO;
import com.smartdine.modules.order.mapper.OrderItemMapper;
import com.smartdine.modules.order.mapper.OrderMapper;
import com.smartdine.modules.order.mapper.StatusLogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class OrderService {

    public static final int STATUS_UNPAID = 0;
    public static final int STATUS_PAID = 1;
    public static final int STATUS_MAKING = 2;
    public static final int STATUS_DONE = 3;
    public static final int STATUS_CANCELLED = 4;

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final StatusLogMapper statusLogMapper;
    private final CartMapper cartMapper;
    private final DishMapper dishMapper;

    public OrderService(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                        StatusLogMapper statusLogMapper, CartMapper cartMapper,
                        DishMapper dishMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.statusLogMapper = statusLogMapper;
        this.cartMapper = cartMapper;
        this.dishMapper = dishMapper;
    }

    /**
     * 从购物车下单 —— 全链路事务：
     * 校验 -> 扣库存(条件UPDATE防超卖) -> 写订单+明细(价格快照) -> 写状态日志 -> 清空购物车
     */
    @Transactional
    public OrderDetailVO create(Long userId, CreateOrderReq req) {
        List<CartItem> cartItems = cartMapper.selectList(
                new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        if (cartItems.isEmpty()) {
            throw new BizException("购物车为空，无法下单");
        }

        BigDecimal total = BigDecimal.ZERO;
        // 第一遍：校验菜品并计算总额（此时不写库）
        java.util.Map<Long, Dish> dishMap = new java.util.HashMap<>();
        for (CartItem ci : cartItems) {
            Dish dish = dishMapper.selectById(ci.getDishId());
            if (dish == null || dish.getStatus() != 1) {
                throw new BizException("菜品已下架，请从购物车移除后再下单");
            }
            dishMap.put(ci.getDishId(), dish);
            total = total.add(dish.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        Order order = new Order();
        order.setOrderNo(genOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus(STATUS_UNPAID);
        order.setPointsEarned(BigDecimal.ZERO);
        order.setRemark(req.remark());
        orderMapper.insert(order);

        // 第二遍：扣库存(条件UPDATE防超卖) + 写明细快照
        for (CartItem ci : cartItems) {
            Dish dish = dishMap.get(ci.getDishId());
            // 乐观锁思想：条件更新扣库存，影响行数为0说明库存不足，事务回滚
            int rows = dishMapper.deductStock(dish.getId(), ci.getQuantity());
            if (rows == 0) {
                throw new BizException("「" + dish.getName() + "」库存不足");
            }
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setDishId(dish.getId());
            item.setDishName(dish.getName());
            item.setDishPrice(dish.getPrice());
            item.setQuantity(ci.getQuantity());
            item.setSpecInfo(ci.getSpecInfo());
            orderItemMapper.insert(item);
        }

        logStatus(order.getId(), null, STATUS_UNPAID, 1, userId, "下单成功");
        cartMapper.delete(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId));
        return detail(userId, order.getId());
    }

    /** 会员订单分页 */
    public Page<OrderDetailVO> page(Long userId, Integer status, long page, long size) {
        LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(status != null, Order::getStatus, status)
                .orderByDesc(Order::getId);
        Page<Order> p = orderMapper.selectPage(new Page<>(page, size), qw);
        Page<OrderDetailVO> vo = new Page<>(p.getCurrent(), p.getSize(), p.getTotal());
        vo.setRecords(p.getRecords().stream().map(this::toDetail).toList());
        return vo;
    }

    public OrderDetailVO detail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw BizException.notFound("订单不存在");
        }
        return toDetail(order);
    }

    /** 取消待支付订单：事务内回补库存 + 状态流转 */
    @Transactional
    public void cancel(Long userId, Long orderId) {
        Order order = requireOwned(userId, orderId);
        if (order.getStatus() != STATUS_UNPAID) {
            throw new BizException("仅待支付订单可取消");
        }
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem it : items) {
            dishMapper.update(null, new LambdaUpdateWrapper<Dish>()
                    .eq(Dish::getId, it.getDishId())
                    .setSql("stock = stock + " + it.getQuantity()));
        }
        changeStatus(order, STATUS_CANCELLED, 1, userId, "会员取消订单");
    }

    /** 支付成功后由 PaymentService 调用：状态流转 + 发积分（同事务） */
    @Transactional
    public void markPaid(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw BizException.notFound("订单不存在");
        }
        if (order.getStatus() != STATUS_UNPAID) {
            return; // 幂等：已支付/已取消直接返回
        }
        changeStatus(order, STATUS_PAID, 3, null, "支付成功");
        order.setPaidAt(LocalDateTime.now());
        order.setPointsEarned(order.getTotalAmount().divideToIntegralValue(BigDecimal.TEN));
        orderMapper.updateById(order);
    }

    public void changeStatus(Order order, int toStatus, int operatorType, Long operatorId, String remark) {
        Integer from = order.getStatus();
        order.setStatus(toStatus);
        orderMapper.updateById(order);
        logStatus(order.getId(), from, toStatus, operatorType, operatorId, remark);
    }

    public void logStatus(Long orderId, Integer from, int to, int operatorType, Long operatorId, String remark) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setFromStatus(from);
        log.setToStatus(to);
        log.setOperatorType(operatorType);
        log.setOperatorId(operatorId);
        log.setRemark(remark);
        statusLogMapper.insert(log);
    }

    private Order requireOwned(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw BizException.notFound("订单不存在");
        }
        return order;
    }

    private OrderDetailVO toDetail(Order order) {
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId()));
        List<OrderItemVO> itemVOs = items.stream()
                .map(i -> new OrderItemVO(i.getDishId(), i.getDishName(), i.getDishPrice(),
                        i.getQuantity(), i.getSpecInfo()))
                .toList();
        return new OrderDetailVO(order.getId(), order.getOrderNo(), order.getTotalAmount(),
                order.getStatus(), order.getPointsEarned(), order.getRemark(),
                order.getPaidAt(), order.getCreatedAt(), itemVOs);
    }

    private String genOrderNo() {
        return "SD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }
}
