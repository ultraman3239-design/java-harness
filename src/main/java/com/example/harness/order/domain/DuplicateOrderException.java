package com.example.harness.order.domain;

public class DuplicateOrderException extends RuntimeException {

  public DuplicateOrderException(String orderNo) {
    super("Order number already exists: " + orderNo);
  }
}
