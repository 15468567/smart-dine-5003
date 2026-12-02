package com.smartdine.modules.payment.dto;

import java.math.BigDecimal;

public final class PaymentDtos {

    public record PayResp(String payNo, String orderNo, BigDecimal amount, Integer status) {}

    private PaymentDtos() {}
}
