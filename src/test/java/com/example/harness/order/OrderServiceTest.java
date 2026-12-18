package com.example.harness.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.example.harness.order.api.dto.CreateOrderRequest;
import com.example.harness.order.domain.DuplicateOrderException;
import com.example.harness.order.domain.Order;
import com.example.harness.order.domain.OrderNotFoundException;
import com.example.harness.order.repository.OrderRepository;
import com.example.harness.order.service.OrderService;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock private OrderRepository repository;

  @InjectMocks private OrderService service;

  @Test
  void createRejectsDuplicateOrderNumber() {
    when(repository.findByOrderNo("ORD-1"))
        .thenReturn(Optional.of(new Order("ORD-1", BigDecimal.ONE)));

    assertThrows(
        DuplicateOrderException.class,
        () -> service.create(new CreateOrderRequest("ORD-1", BigDecimal.ONE)));
  }

  @Test
  void createPersistsNewOrder() {
    when(repository.findByOrderNo("ORD-2")).thenReturn(Optional.empty());
    when(repository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

    var response = service.create(new CreateOrderRequest("ORD-2", new BigDecimal("99.90")));

    assertEquals("ORD-2", response.orderNo());
    assertEquals("CREATED", response.status());
    assertEquals(0, new BigDecimal("99.90").compareTo(response.amount()));
  }

  @Test
  void getByIdThrowsWhenMissing() {
    when(repository.findById(42L)).thenReturn(Optional.empty());
    assertThrows(OrderNotFoundException.class, () -> service.getById(42L));
  }
}
