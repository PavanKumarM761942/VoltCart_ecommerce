package com.example.ecommerce.service;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;

@Service
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    User u = userRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    String rawRole = u.getRole();
    if (rawRole == null || rawRole.isBlank()) {
        rawRole = "USER";
    }
    // ensure role name starts with ROLE_ for Spring Security
    String role = rawRole.startsWith("ROLE_") ? rawRole : "ROLE_" + rawRole;
    SimpleGrantedAuthority authority = new SimpleGrantedAuthority(role);

    return org.springframework.security.core.userdetails.User
        .withUsername(u.getUsername())
        .password(u.getPassword())
        .authorities(List.of(authority))
        .accountExpired(false)
        .accountLocked(false)
        .credentialsExpired(false)
        .disabled(!u.isEnabled())
        .build();
    }

    public User save(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new IllegalStateException("Username already exists");
        }
        if (user.getRole() == null) {
            user.setRole("USER");
        }
        if (user.getLoginCount() == null) {
            user.setLoginCount(0L);
        }
        return userRepository.save(user);
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }

    public java.util.List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateRole(Long id, String newRole) {
        var u = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (newRole == null || newRole.isBlank()) {
            newRole = "USER";
        }
        // store without ROLE_ prefix to keep DB values concise
        String stored = newRole.startsWith("ROLE_") ? newRole.substring(5) : newRole;
        u.setRole(stored);
        return userRepository.save(u);
    }

    public User toggleEnabled(Long id) {
        var u = userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setEnabled(!u.isEnabled());
        return userRepository.save(u);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}