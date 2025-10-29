package com.example.ecommerce.controller;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.UserRepository;
import com.example.ecommerce.service.ProductService;

@Controller
public class AdminController {

    private final ProductService productService;
    private final UserRepository userRepository;

    public AdminController(ProductService productService, UserRepository userRepository) {
        this.productService = productService;
        this.userRepository = userRepository;
    }

    @GetMapping({"/admin", "/admin/dashboard"})
    public String dashboard(Model model) {
        List<Product> products = productService.getAllProducts();

        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        Map<Long, String> formattedPrices = new HashMap<>();
        for (Product p : products) {
            formattedPrices.put(p.getId(), nf.format(p.getPrice()));
        }

        long loggedInUsers = userRepository.countByLoginCountGreaterThan(0L);

        // Load users for the admin dashboard
        var users = userRepository.findAll();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        Map<Long, String> userRegistration = new HashMap<>();
        for (var u : users) {
            if (u.getCreatedAt() != null) {
                userRegistration.put(u.getId(), dtf.format(u.getCreatedAt()));
            } else {
                userRegistration.put(u.getId(), "-");
            }
        }

        model.addAttribute("products", products);
        model.addAttribute("formattedPrices", formattedPrices);
        model.addAttribute("loggedInUsers", loggedInUsers);
        model.addAttribute("users", users);
        model.addAttribute("userRegistration", userRegistration);
        model.addAttribute("newProduct", new Product());
        // Return the new root-level admin dashboard template
        return "admin-dashboard";
    }

    @PostMapping("/admin/products")
    public String saveProduct(@ModelAttribute("product") Product product) {
        if (product.getPrice() == null) {
            product.setPrice(BigDecimal.ZERO);
        }
        productService.save(product);
        return "redirect:/admin";
    }

    @GetMapping("/admin/products/new")
    public String newProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "admin/edit-product";
    }

    @GetMapping("/admin/products/{id}/edit")
    public String editProductForm(@PathVariable Long id, Model model) {
        Product p = productService.get(id);
        if (p == null) {
            return "redirect:/admin";
        }
        model.addAttribute("product", p);
        return "admin/edit-product";
    }

    @PostMapping("/admin/products/{id}/price")
    public String updatePrice(@PathVariable Long id, @RequestParam("price") String priceStr) {
        try {
            // Remove common currency formatting and commas
            String cleaned = priceStr.replaceAll("[^0-9.\\-]", "");
            BigDecimal newPrice = new BigDecimal(cleaned);
            productService.updateProductPrice(id, newPrice);
        } catch (Exception ex) {
            // ignore or log
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/{id}/delete")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "redirect:/admin";
    }

    // --- User management actions for admin ---
    @PostMapping("/admin/users/{id}/role")
    public String changeUserRole(@PathVariable Long id, @RequestParam("role") String role) {
        try {
            // Accept either ROLE_ADMIN or ADMIN
            userRepository.findById(id).ifPresent(u -> {
                String stored = role.startsWith("ROLE_") ? role.substring(5) : role;
                u.setRole(stored);
                userRepository.save(u);
            });
        } catch (Exception ex) {
            // ignore/log
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/users/{id}/toggle")
    public String toggleUserEnabled(@PathVariable Long id) {
        try {
            var u = userRepository.findById(id);
            if (u.isPresent()) {
                var user = u.get();
                user.setEnabled(!user.isEnabled());
                userRepository.save(user);
            }
        } catch (Exception ex) {
            // ignore/log
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        try {
            userRepository.deleteById(id);
        } catch (Exception ex) {
            // ignore/log
        }
        return "redirect:/admin";
    }
}
