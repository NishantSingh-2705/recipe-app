package com.example.recipies.service;

import com.example.recipies.model.User;
import com.example.recipies.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    @Test
    void signup_emailAlreadyExists_returnsMessage() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(new User()));
        String res = userService.signup("a@b.com", "Name", "pass");
        assertThat(res).isEqualTo("Email already exists!");
        verify(userRepository, never()).save(any());
    }

    @Test
    void signup_newUser_savesAndReturnsSuccess() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass")).thenReturn("ENC");

        String res = userService.signup("a@b.com", "Name", "pass");

        assertThat(res).isEqualTo("User registered successfully!");
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void login_invalidEmailOrPassword_returnsMessage() {
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.empty());
        String res = userService.login("a@b.com", "pass");
        assertThat(res).isEqualTo("Invalid email or password!");
    }

    @Test
    void login_validCredentials_returnsToken() {
        User u = new User();
        u.setEmail("a@b.com");
        u.setFullName("Name");
        u.setId(1L);
        u.setPassword("ENC");
        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("pass", "ENC")).thenReturn(true);
        // Provide a real HMAC key for JJWT
        javax.crypto.SecretKey key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                "0123456789ABCDEF0123456789ABCDEF".getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
        when(jwtService.getSigningKey()).thenReturn(key);

        String token = userService.login("a@b.com", "pass");

        assertThat(token).isNotBlank();
        // Token is a JWT compact string; we can't assert full structure here, just non-blank
    }
}


