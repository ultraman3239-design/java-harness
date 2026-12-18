package com.example.harness.order.service;

import com.example.harness.order.api.dto.CreateOrderRequest;
import com.example.harness.order.api.dto.OrderResponse;
import com.example.harness.order.domain.DuplicateOrderException;
import com.example.harness.order.domain.Order;
import com.example.harness.order.domain.OrderNotFoundException;
import com.example.harness.order.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final OrderRepository repository;

  public OrderService(OrderRepository repository) {
    this.repository = repository;
  }

  @Transactional
  public OrderResponse create(CreateOrderRequest request) {
    if (repository.findByOrderNo(request.orderNo()).isPresent()) {
      throw new DuplicateOrderException(request.orderNo());
    }
    Order saved = repository.save(new Order(request.orderNo(), request.amount()));
    return OrderResponse.from(saved);
  }

  @Transactional(readOnly = true)
  public OrderResponse getById(Long id) {
    return repository
        .findById(id)
        .map(OrderResponse::from)
        .orElseThrow(() -> new OrderNotFoundException(id));
  }

  @Transactional(readOnly = true)
  public List<OrderResponse> list() {
    return repository.findAll().stream().map(OrderResponse::from).toList();
  }

  @Transactional
  public OrderResponse pay(Long id) {
    Order order = repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    order.markPaid();
    return OrderResponse.from(order);
  }

  @Transactional
  public OrderResponse cancel(Long id) {
    Order order = repository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    order.markCancelled();
    return OrderResponse.from(order);
  }
}
