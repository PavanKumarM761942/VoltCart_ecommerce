package com.example.ecommerce.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.ecommerce.model.Product;
import com.example.ecommerce.repository.ProductRepository;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findProducts(String search, String sort, BigDecimal minPrice, BigDecimal maxPrice) {
        List<Product> products = productRepository.findAll();
        // Initialize the images collection for each product
        products.forEach(p -> p.getImages().size());

        // Apply search filter
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase();
            products = products.stream()
                .filter(p -> p.getName().toLowerCase().contains(searchLower) ||
                           (p.getDescription() != null && p.getDescription().toLowerCase().contains(searchLower)))
                .collect(Collectors.toList());
        }

        // Apply price filters
        if (minPrice != null) {
            products = products.stream()
                .filter(p -> p.getPrice().compareTo(minPrice) >= 0)
                .collect(Collectors.toList());
        }
        if (maxPrice != null) {
            products = products.stream()
                .filter(p -> p.getPrice().compareTo(maxPrice) <= 0)
                .collect(Collectors.toList());
        }

        // Apply sorting
        if (sort != null) {
            switch (sort.toLowerCase()) {
                case "price_asc" -> products.sort((a, b) -> a.getPrice().compareTo(b.getPrice()));
                case "price_desc" -> products.sort((a, b) -> b.getPrice().compareTo(a.getPrice()));
                case "name_asc" -> products.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
                case "name_desc" -> products.sort((a, b) -> b.getName().compareToIgnoreCase(a.getName()));
            }
        }

        return products;
    }

    public List<Product> listAll() {
        return productRepository.findAll();
    }

    // New convenience methods for admin operations
    public List<Product> getAllProducts() {
        return listAll();
    }

    public Product addProduct(Product product) {
        return save(product);
    }

    public Product updateProductPrice(Long id, java.math.BigDecimal newPrice) {
        Product p = get(id);
        if (p == null) return null;
        p.setPrice(newPrice);
        return save(p);
    }

    public void deleteProduct(Long id) {
        delete(id);
    }

    public Product get(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}