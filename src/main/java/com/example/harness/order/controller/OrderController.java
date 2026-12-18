package com.example.harness.order.controller;

import com.example.harness.order.api.dto.CreateOrderRequest;
import com.example.harness.order.api.dto.OrderResponse;
import com.example.harness.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@Tag(name = "Orders", description = "订单管理")
public class OrderController {

  private final OrderService service;

  public OrderController(OrderService service) {
    this.service = service;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "创建订单", description = "订单号全局唯一，重复返回 409")
  public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
    return service.create(request);
  }

  @GetMapping
  @Operation(summary = "查询订单列表")
  public List<OrderResponse> list() {
    return service.list();
  }

  @GetMapping("/{id}")
  @Operation(summary = "按 ID 查询订单")
  public OrderResponse getById(@PathVariable Long id) {
    return service.getById(id);
  }

  @PostMapping("/{id}/pay")
  @Operation(summary = "标记订单为已支付")
  public OrderResponse pay(@PathVariable Long id) {
    return service.pay(id);
  }

  @PostMapping("/{id}/cancel")
  @Operation(summary = "取消订单")
  public OrderResponse cancel(@PathVariable Long id) {
    return service.cancel(id);
  }
}
