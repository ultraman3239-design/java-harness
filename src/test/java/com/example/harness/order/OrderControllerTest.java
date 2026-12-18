package com.example.harness.order;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void createOrderReturnsCreatedAndBody() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderNo\":\"ORD-100\",\"amount\":199.00}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.orderNo").value("ORD-100"))
        .andExpect(jsonPath("$.status").value("CREATED"));
  }

  @Test
  void invalidRequestReturnsBadRequest() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderNo\":\"\",\"amount\":0}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
  }

  @Test
  void getMissingOrderReturnsNotFound() throws Exception {
    mockMvc
        .perform(get("/api/v1/orders/999999"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value("NOT_FOUND"));
  }

  @Test
  void openApiExposesAgreedContract() throws Exception {
    mockMvc
        .perform(get("/v3/api-docs"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.paths['/api/v1/orders']").exists())
        .andExpect(jsonPath("$.paths['/api/v1/orders/{id}'].get").exists())
        .andExpect(jsonPath("$.components.schemas.CreateOrderRequest").exists())
        .andExpect(jsonPath("$.components.schemas.OrderResponse").exists());
  }
}
