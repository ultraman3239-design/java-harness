package com.example.harness.contract;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.harness.order.domain.Order;
import com.example.harness.order.repository.OrderRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Tag("integration")
@Testcontainers
@SpringBootTest
class OrderRepositoryIT {

  @Container @ServiceConnection
  static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

  @Autowired private OrderRepository repository;

  @Test
  void persistsOrderInRealPostgres() {
    Order saved = repository.save(new Order("ORD-IT-1", new BigDecimal("12.34")));

    assertNotNull(saved.getId());
    assertTrue(repository.findByOrderNo("ORD-IT-1").isPresent());
  }
}
