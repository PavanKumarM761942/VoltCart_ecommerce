package com.example.ecommerce.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.service.ProductService;

@Controller
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public String list(Model model,
                      @RequestParam(required = false) String search,
                      @RequestParam(required = false) String sort,
                      @RequestParam(required = false) BigDecimal minPrice,
                      @RequestParam(required = false) BigDecimal maxPrice) {
        // Add flash messages to the model if they exist
        if (!model.containsAttribute("success")) {
            model.addAttribute("success", model.asMap().get("success"));
        }
        if (!model.containsAttribute("error")) {
            model.addAttribute("error", model.asMap().get("error"));
        }
        
        List<Product> products = productService.findProducts(search, sort, minPrice, maxPrice);
        model.addAttribute("products", products);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "products";
    }

    @GetMapping("/product/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Product p = productService.get(id);
        if (p == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", p);
        return "product";
    }
}