package com.example.ecommerce.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;

@Configuration
public class AdminDebugRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminDebugRunner.class);

    @Bean
    @ConditionalOnProperty(name = "admin.debug.enabled", havingValue = "true", matchIfMissing = false)
    public CommandLineRunner printUsers(UserRepository userRepository) {
        return args -> {
            List<User> users = userRepository.findAll();
            log.info("---- DB USERS (startup) ----");
            if (users.isEmpty()) {
                log.info("(no users found)");
            }
            for (User u : users) {
                log.info("User: {} | role: {} | enabled: {} | email: {}", u.getUsername(), u.getRole(), u.isEnabled(), u.getEmail());
            }
            log.info("---------------------------");
        };
    }
}
