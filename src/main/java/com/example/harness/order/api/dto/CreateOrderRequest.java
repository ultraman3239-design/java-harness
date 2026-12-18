package com.example.harness.order.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "创建订单请求")
public record CreateOrderRequest(
    @Schema(description = "订单号，全局唯一", example = "ORD-20260001") @NotBlank @Size(max = 64)
        String orderNo,
    @Schema(description = "订单金额", example = "199.00")
        @NotNull
        @DecimalMin(value = "0.01")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount) {}
