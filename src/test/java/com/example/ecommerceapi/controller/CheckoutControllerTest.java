package com.example.ecommerceapi.controller;

import com.example.ecommerceapi.IntegrationTest;
import com.example.ecommerceapi.dto.AuthResponse;
import com.example.ecommerceapi.dto.OrderResponse;
import com.example.ecommerceapi.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CheckoutControllerTest extends IntegrationTest {

    @Test
    void shouldCheckoutAndBeIdempotent() throws Exception {
        String token = registerAndGetToken();
        Long productId = createProduct(token, "{\"name\":\"Laptop\",\"description\":\"Light\",\"price\":1000.00,\"stock\":5}");

        // add to cart
        mockMvc.perform(post("/api/cart/add")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isOk());

        String key = "key-" + UUID.randomUUID();
        // first checkout
        MvcResult checkoutResult = mockMvc.perform(post("/api/orders/checkout")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idempotencyKey\":\"" + key + "\"}"))
                .andExpect(status().isOk())
                .andReturn();

        OrderResponse order = objectMapper.readValue(checkoutResult.getResponse().getContentAsString(), OrderResponse.class);
        assertThat(order.getTotalPrice()).isEqualByComparingTo(new BigDecimal("2000.00"));
        Long orderId = order.getId();

        // ensure stock was deducted
        Product afterCheckout = getProduct(productId);
        assertThat(afterCheckout.getStock()).isEqualTo(3);

        // second checkout should reuse
        MvcResult secondCheckout = mockMvc.perform(post("/api/orders/checkout")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idempotencyKey\":\"" + key + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        OrderResponse sameOrder = objectMapper.readValue(secondCheckout.getResponse().getContentAsString(), OrderResponse.class);
        assertThat(sameOrder.getId()).isEqualTo(orderId);

        Product afterSecond = getProduct(productId);
        assertThat(afterSecond.getStock()).isEqualTo(3);
    }

    @Test
    void shouldRollbackWhenStockLow() throws Exception {
        String token = registerAndGetToken();
        Long productId = createProduct(token, "{\"name\":\"Cable\",\"description\":\"\",\"price\":10.00,\"stock\":1}");

        // request more than stock
        mockMvc.perform(post("/api/cart/add")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":" + productId + ",\"quantity\":2}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/orders/checkout")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idempotencyKey\":\"bad-key\"}"))
                .andExpect(status().isBadRequest());

        Product after = getProduct(productId);
        assertThat(after.getStock()).isEqualTo(1);
    }

    private String registerAndGetToken() throws Exception {
        String username = "user_" + UUID.randomUUID();
        String password = "pass1234";
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        AuthResponse response = objectMapper.readValue(result.getResponse().getContentAsString(), AuthResponse.class);
        return response.getToken();
    }

    private Long createProduct(String token, String json) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andReturn();
        Product product = objectMapper.readValue(result.getResponse().getContentAsString(), Product.class);
        return product.getId();
    }

    private Product getProduct(Long id) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/products/" + id))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), Product.class);
    }
}
