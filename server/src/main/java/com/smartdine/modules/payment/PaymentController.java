package com.smartdine.modules.payment;

import com.smartdine.common.Result;
import com.smartdine.modules.payment.dto.PaymentDtos.PayResp;
import com.smartdine.security.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "支付（mock）")
@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "发起支付（模拟渠道，立即回调成功）")
    @PostMapping("/orders/{id}/pay")
    public Result<PayResp> pay(@PathVariable Long id) {
        return Result.ok(paymentService.pay(UserContext.requireMemberId(), id));
    }

    @Operation(summary = "支付回调（幂等）")
    @PostMapping("/payments/callback")
    public Result<Void> callback(@RequestBody Map<String, String> body) {
        paymentService.handleCallback(body.get("payNo"));
        return Result.ok();
    }
}
