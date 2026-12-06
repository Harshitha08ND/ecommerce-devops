package com.shop.backend;

import com.shop.backend.controller.ProductController;
import com.shop.backend.model.Product;
import com.shop.backend.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductRepository repo;

    @Test
    void shouldReturnAllProducts() throws Exception {
        Product p = new Product();
        p.setId(1L);
        p.setName("Mechanical Keyboard");
        p.setPrice(2499.0);
        p.setStock(10);

        when(repo.findAll()).thenReturn(List.of(p));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Mechanical Keyboard"));
    }

    @Test
    void shouldPlaceOrderWhenStockIsAvailable() throws Exception {
        Product p = new Product();
        p.setId(1L);
        p.setName("Mechanical Keyboard");
        p.setPrice(2000.0);
        p.setStock(5);

        when(repo.findById(1L)).thenReturn(Optional.of(p));

        mockMvc.perform(post("/api/orders/1?quantity=2"))
                .andExpect(status().isOk())
                .andExpect(content().string("Order placed! Total: ₹4000.0"));
    }

    @Test
    void shouldRejectOrderWhenOutOfStock() throws Exception {
        Product p = new Product();
        p.setId(1L);
        p.setName("Mechanical Keyboard");
        p.setPrice(2000.0);
        p.setStock(1);

        when(repo.findById(1L)).thenReturn(Optional.of(p));

        mockMvc.perform(post("/api/orders/1?quantity=5"))
                .andExpect(status().isBadRequest());
    }
}