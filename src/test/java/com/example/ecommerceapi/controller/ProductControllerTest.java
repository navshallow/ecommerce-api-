package com.example.ecommerceapi.controller;

import com.example.ecommerceapi.IntegrationTest;
import com.example.ecommerceapi.dto.AuthResponse;
import com.example.ecommerceapi.model.Product;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ProductControllerTest extends IntegrationTest {

    @Test
    void shouldDoProductCrud() throws Exception {
        String token = registerAndGetToken();

        // create product
        String body = "{\"name\":\"Phone\",\"description\":\"Cool\",\"price\":499.99,\"stock\":5}";
        MvcResult createResult = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Product created = objectMapper.readValue(createResult.getResponse().getContentAsString(), Product.class);
        assertThat(created.getId()).isNotNull();
        assertThat(created.getStock()).isEqualTo(5);

        MvcResult getResult = mockMvc.perform(get("/api/products/" + created.getId()))
                .andExpect(status().isOk())
                .andReturn();
        Product fetched = objectMapper.readValue(getResult.getResponse().getContentAsString(), Product.class);
        assertThat(fetched.getName()).isEqualTo("Phone");

        // update product
        String updateBody = "{\"name\":\"Phone\",\"description\":\"Updated\",\"price\":599.99,\"stock\":9}";
        MvcResult updateResult = mockMvc.perform(put("/api/products/" + created.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateBody))
                .andExpect(status().isOk())
                .andReturn();
        Product updated = objectMapper.readValue(updateResult.getResponse().getContentAsString(), Product.class);
        assertThat(updated.getPrice()).isEqualByComparingTo(new BigDecimal("599.99"));
        assertThat(updated.getStock()).isEqualTo(9);

        mockMvc.perform(delete("/api/products/" + created.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        // fetch should now fail
        mockMvc.perform(get("/api/products/" + created.getId()))
                .andExpect(status().isBadRequest());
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
}
