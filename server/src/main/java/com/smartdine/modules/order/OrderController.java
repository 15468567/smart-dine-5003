package com.smartdine.modules.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smartdine.common.Result;
import com.smartdine.modules.order.dto.OrderDtos.CreateOrderReq;
import com.smartdine.modules.order.dto.OrderDtos.OrderDetailVO;
import com.smartdine.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "订单")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @Operation(summary = "从购物车下单")
    @PostMapping
    public Result<OrderDetailVO> create(@RequestBody(required = false) CreateOrderReq req) {
        Long userId = UserContext.requireMemberId();
        return Result.ok(orderService.create(userId, req == null ? new CreateOrderReq(null) : req));
    }

    @Operation(summary = "我的订单（分页）")
    @GetMapping
    public Result<Page<OrderDetailVO>> page(@RequestParam(required = false) Integer status,
                                            @RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size) {
        return Result.ok(orderService.page(UserContext.requireMemberId(), status, page, size));
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.ok(orderService.detail(UserContext.requireMemberId(), id));
    }

    @Operation(summary = "取消待支付订单（回补库存）")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancel(UserContext.requireMemberId(), id);
        return Result.ok();
    }
}
