package com.smartdine.modules.payment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartdine.common.BizException;
import com.smartdine.entity.Order;
import com.smartdine.entity.Payment;
import com.smartdine.modules.member.PointsService;
import com.smartdine.modules.order.OrderService;
import com.smartdine.modules.order.dto.OrderDtos.OrderDetailVO;
import com.smartdine.modules.order.mapper.OrderMapper;
import com.smartdine.modules.payment.dto.PaymentDtos.PayResp;
import com.smartdine.modules.payment.mapper.PaymentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 课程项目使用 mock 支付渠道：
 * pay() 创建待支付记录并"立即模拟回调成功"，串起 支付 -> 订单状态 -> 积分发放 全链路。
 * 幂等设计：pay_no 唯一 + 订单状态机校验，重复调用不会产生重复积分。
 */
@Service
public class PaymentService {

    private final PaymentMapper paymentMapper;
    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final PointsService pointsService;

    public PaymentService(PaymentMapper paymentMapper, OrderMapper orderMapper,
                          OrderService orderService, PointsService pointsService) {
        this.paymentMapper = paymentMapper;
        this.orderMapper = orderMapper;
        this.orderService = orderService;
        this.pointsService = pointsService;
    }

    @Transactional
    public PayResp pay(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw BizException.notFound("订单不存在");
        }
        if (order.getStatus() != OrderService.STATUS_UNPAID) {
            throw new BizException("订单状态不允许支付");
        }

        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setPayNo(genPayNo());
        payment.setAmount(order.getTotalAmount());
        payment.setChannel("mock");
        payment.setStatus(0);
        paymentMapper.insert(payment);

        // 模拟支付网关回调成功（真实项目中由异步回调触发）
        handleCallbackInternal(payment.getPayNo());
        return new PayResp(payment.getPayNo(), order.getOrderNo(), payment.getAmount(), 1);
    }

    /** 对外回调接口：幂等，重复回调直接返回 */
    @Transactional
    public void handleCallback(String payNo) {
        handleCallbackInternal(payNo);
    }

    private void handleCallbackInternal(String payNo) {
        Payment payment = paymentMapper.selectOne(
                new LambdaQueryWrapper<Payment>().eq(Payment::getPayNo, payNo));
        if (payment == null) {
            throw BizException.notFound("支付流水不存在");
        }
        if (payment.getStatus() == 1) {
            return; // 幂等：已成功
        }
        payment.setStatus(1);
        payment.setPaidAt(LocalDateTime.now());
        paymentMapper.updateById(payment);

        // 状态流转 + 计算应得积分（同事务）
        orderService.markPaid(payment.getOrderId());
        Order order = orderMapper.selectById(payment.getOrderId());
        pointsService.earn(order.getUserId(), order.getPointsEarned(),
                "order_pay", order.getId(), "订单支付返积分");
    }

    public OrderDetailVO detail(Long userId, Long orderId) {
        return orderService.detail(userId, orderId);
    }

    private String genPayNo() {
        return "PAY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(1000, 9999);
    }
}
