package com.example.ecommerce.service;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.ecommerce.model.User;
import com.example.ecommerce.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unused")
class UserServiceTest {

    @Mock
    UserRepository userRepository;

    @InjectMocks
    UserService userService;

    @Test
    void save_setsDefaultsAndPersists() {
        User u = new User();
        u.setUsername("alice");
        u.setPassword("pass");
        // simulate missing values that save() should default
        u.setRole(null);
        u.setLoginCount(null);

        when(userRepository.findByUsername("alice")).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User saved = userService.save(u);

        assertNotNull(saved);
        assertEquals("alice", saved.getUsername());
        assertEquals("USER", saved.getRole());
        assertEquals(0L, saved.getLoginCount());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void save_whenUsernameExists_throws() {
        User existing = new User();
        existing.setUsername("bob");
        when(userRepository.findByUsername("bob")).thenReturn(Optional.of(existing));

        User candidate = new User();
        candidate.setUsername("bob");
        candidate.setPassword("x");

    var ex = assertThrows(IllegalStateException.class, () -> userService.save(candidate));
    assertNotNull(ex);
    verify(userRepository, never()).save(any());
    }

    @Test
    void loadUserByUsername_returnsUserDetails_withRolePrefix() {
        User u = new User();
        u.setUsername("carol");
        u.setPassword("s3cr3t");
        u.setRole("ADMIN");

        when(userRepository.findByUsername("carol")).thenReturn(Optional.of(u));

        var details = userService.loadUserByUsername("carol");

        assertEquals("carol", details.getUsername());
        assertEquals("s3cr3t", details.getPassword());
        assertTrue(details.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void updateRole_storesWithoutRolePrefix() {
        User u = new User();
        u.setId(42L);
        u.setUsername("dave");
        u.setRole("USER");

        when(userRepository.findById(42L)).thenReturn(Optional.of(u));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User updated = userService.updateRole(42L, "ROLE_ADMIN");

        assertEquals("ADMIN", updated.getRole());
        verify(userRepository).save(updated);
    }

    @Test
    void toggleEnabled_flipsAndSaves() {
        User u = new User();
        u.setId(7L);
        u.setUsername("ellen");
        u.setEnabled(true);

        when(userRepository.findById(7L)).thenReturn(Optional.of(u));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User toggled = userService.toggleEnabled(7L);

        assertFalse(toggled.isEnabled());
        verify(userRepository).save(toggled);
    }

    @Test
    void deleteUser_delegatesToRepository() {
        doNothing().when(userRepository).deleteById(99L);

        userService.deleteUser(99L);

        verify(userRepository).deleteById(99L);
    }
}
