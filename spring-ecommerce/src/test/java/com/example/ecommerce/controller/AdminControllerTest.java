package com.example.ecommerce.controller;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.service.ProductService;

class AdminControllerTest {

    MockMvc mockMvc;
    ProductService productService;
    UserRepository userRepository;
    AdminController controller;

    @BeforeEach
    @SuppressWarnings("unused")
    void setup() {
        // Use a lightweight stub of ProductService to avoid Mockito class mocking issues
        productService = new ProductService(null) {
            @Override
            public java.util.List<Product> getAllProducts() {
                return java.util.Collections.emptyList();
            }
        };
        userRepository = mock(UserRepository.class);
        controller = new AdminController(productService, userRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void getAdminDashboardShowsProducts() throws Exception {
        var p = new Product();
        p.setId(1L);
        p.setName("Test");
        p.setPrice(BigDecimal.valueOf(9.99));

        // create a controller with a ProductService stub that returns the product
        productService = new ProductService(null) {
            @Override
            public java.util.List<Product> getAllProducts() {
                return List.of(p);
            }
        };
        userRepository = mock(UserRepository.class);
        when(userRepository.countByLoginCountGreaterThan(0L)).thenReturn(0L);
        when(userRepository.findAll()).thenReturn(List.of());

        controller = new AdminController(productService, userRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(model().attributeExists("products"))
                .andExpect(view().name("admin-dashboard"));
    }
}
