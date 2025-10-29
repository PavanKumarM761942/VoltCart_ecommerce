package com.example.ecommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.model.CartItem;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.CartItemRepository;

@Service
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    public CartService(CartItemRepository cartItemRepository, ProductService productService) {
        this.cartItemRepository = cartItemRepository;
        this.productService = productService;
    }

    public List<CartItem> getCartItems(User user) {
        return cartItemRepository.findByUser(user);
    }

    @Transactional
    public CartItem addToCart(User user, Long productId, Integer quantity) {
        Product product = productService.get(productId);
        if (product == null || product.getStock() < quantity) {
            throw new IllegalStateException("Product not available in requested quantity");
        }

        CartItem cartItem = new CartItem(user, product, quantity);
        return cartItemRepository.save(cartItem);
    }

    @Transactional
    public void removeFromCart(Long cartItemId, User user) {
        cartItemRepository.findById(cartItemId)
            .filter(item -> item.getUser().equals(user))
            .ifPresent(cartItemRepository::delete);
    }

    @Transactional
    public void updateQuantity(Long cartItemId, User user, Integer quantity) {
        cartItemRepository.findById(cartItemId)
            .filter(item -> item.getUser().equals(user))
            .ifPresent(item -> {
                if (item.getProduct().getStock() >= quantity) {
                    item.setQuantity(quantity);
                    cartItemRepository.save(item);
                } else {
                    throw new IllegalStateException("Product not available in requested quantity");
                }
            });
    }

    @Transactional
    public void clearCart(User user) {
        cartItemRepository.deleteByUser(user);
    }
}