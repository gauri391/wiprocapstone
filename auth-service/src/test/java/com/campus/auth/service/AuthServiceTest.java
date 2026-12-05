package com.campus.auth.service;

import com.campus.auth.dto.AuthResponse;
import com.campus.auth.dto.LoginRequest;
import com.campus.auth.dto.RegisterRequest;
import com.campus.auth.entity.Role;
import com.campus.auth.entity.User;
import com.campus.auth.exception.ApiException;
import com.campus.auth.repository.UserRepository;
import com.campus.auth.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private AuthService authService;

    @BeforeEach
    void setUp() {
        JwtUtil jwtUtil = new JwtUtil("test-secret-key-that-is-long-enough-for-hmac-sha-256", 60000);
        authService = new AuthService(userRepository, passwordEncoder, jwtUtil);
    }

    @Test
    void register_newEmail_createsStudentAndReturnsToken() {
        when(userRepository.existsByEmail("asha@college.edu")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(5L);
            return u;
        });

        AuthResponse response = authService.register(new RegisterRequest("Asha", "Asha@College.edu", "secret1"));

        assertEquals("STUDENT", response.role());
        assertEquals("asha@college.edu", response.email());
        assertNotNull(response.token());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_existingEmail_throwsConflict() {
        when(userRepository.existsByEmail("asha@college.edu")).thenReturn(true);

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.register(new RegisterRequest("Asha", "asha@college.edu", "secret1")));

        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
    }

    @Test
    void login_correctCredentials_returnsTokenAndRole() {
        User user = new User("Asha", "asha@college.edu", passwordEncoder.encode("secret1"), Role.STUDENT);
        user.setId(5L);
        when(userRepository.findByEmail("asha@college.edu")).thenReturn(Optional.of(user));

        AuthResponse response = authService.login(new LoginRequest("asha@college.edu", "secret1"));

        assertNotNull(response.token());
        assertEquals("STUDENT", response.role());
        assertEquals(5L, response.id());
    }

    @Test
    void login_wrongPassword_throwsUnauthorized() {
        User user = new User("Asha", "asha@college.edu", passwordEncoder.encode("secret1"), Role.STUDENT);
        when(userRepository.findByEmail("asha@college.edu")).thenReturn(Optional.of(user));

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("asha@college.edu", "wrong-password")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void login_unknownEmail_throwsUnauthorized() {
        when(userRepository.findByEmail("nobody@college.edu")).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.login(new LoginRequest("nobody@college.edu", "secret1")));

        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }
}
