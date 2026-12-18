package com.example.harness.order.api.dto;

import com.example.harness.order.domain.Order;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "订单响应")
public record OrderResponse(
    Long id, String orderNo, BigDecimal amount, String status, Instant createdAt) {

  public static OrderResponse from(Order order) {
    return new OrderResponse(
        order.getId(),
        order.getOrderNo(),
        order.getAmount(),
        order.getStatus().name(),
        order.getCreatedAt());
  }
}
