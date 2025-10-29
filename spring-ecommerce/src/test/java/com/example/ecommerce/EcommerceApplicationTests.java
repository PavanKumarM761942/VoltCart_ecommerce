package com.example.ecommerce;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class EcommerceApplicationTests {

    @SuppressWarnings("unused")
    @DynamicPropertySource
    static void dbProperties(DynamicPropertyRegistry registry) {
        String envUrl = System.getenv("TEST_DB_URL");
        String envUser = System.getenv("TEST_DB_USERNAME");
        String envPass = System.getenv("TEST_DB_PASSWORD");

        if (envUrl != null && !envUrl.isBlank()) {
            // Use external MySQL provided via environment variables
            registry.add("spring.datasource.url", () -> envUrl);
            registry.add("spring.datasource.username", () -> envUser == null ? "" : envUser);
            registry.add("spring.datasource.password", () -> envPass == null ? "" : envPass);
            registry.add("spring.datasource.driverClassName", () -> "com.mysql.cj.jdbc.Driver");
            registry.add("spring.flyway.enabled", () -> "true");
            registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        } else {
            // Fallback to in-memory H2 for environments without an external DB
            registry.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb");
            registry.add("spring.datasource.driverClassName", () -> "org.h2.Driver");
            registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        }
    }

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
        assertNotNull(applicationContext, "Application context should not be null");
    }

    @Test
    void datasourceIsAvailable() {
        String[] dsBeans = applicationContext.getBeanNamesForType(javax.sql.DataSource.class);
        assertTrue(dsBeans.length > 0, "A DataSource bean should be available for tests");
    }

    @Test
    void requiredBeansArePresent() {
        assertAll(
            () -> assertTrue(applicationContext.containsBean("userService"), 
                "UserService bean should exist"),
            () -> assertTrue(applicationContext.containsBean("productService"), 
                "ProductService bean should exist"),
            () -> assertTrue(applicationContext.containsBean("userController"), 
                "UserController bean should exist"),
            () -> assertTrue(applicationContext.containsBean("productController"), 
                "ProductController bean should exist")
        );
    }
}