package com.example.librarymanagement.service;

import com.example.librarymanagement.configuration.JwtService;
import com.example.librarymanagement.dto.AuthResponse;
import com.example.librarymanagement.dto.LoginRequest;
import com.example.librarymanagement.dto.RegisterRequest;
import com.example.librarymanagement.entity.User;
import com.example.librarymanagement.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @InjectMocks
    private AuthServiceImpl authService;
        // Test user registration
        @Test
        void testRegisterUser() {

            RegisterRequest request = new RegisterRequest();
            request.setName("Asha");
            request.setEmail("asha@gmail.com");
            request.setPassword("Test@123");

            when(userRepository.existsByEmail("asha@gmail.com"))
                    .thenReturn(false);

            when(passwordEncoder.encode("Test@123"))
                    .thenReturn("encryptedPassword");

            when(userRepository.save(any(User.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            when(jwtService.generateToken("asha@gmail.com"))
                    .thenReturn("test-jwt-token");

            AuthResponse response = authService.register(request);

            assertNotNull(response);
            assertEquals("test-jwt-token", response.getToken());
            assertEquals("asha@gmail.com", response.getEmail());
            assertEquals("Asha", response.getName());

            verify(userRepository).save(any(User.class));
            verify(passwordEncoder).encode("Test@123");
            verify(jwtService).generateToken("asha@gmail.com");
        }

        // Test duplicate email registration
        @Test
        void testRegisterDuplicateEmail() {

            RegisterRequest request = new RegisterRequest();
            request.setName("Asha");
            request.setEmail("asha@gmail.com");
            request.setPassword("Test@123");

            when(userRepository.existsByEmail("asha@gmail.com"))
                    .thenReturn(true);

            assertThrows(RuntimeException.class,
                    () -> authService.register(request));

            verify(userRepository, never()).save(any(User.class));
        }

        // Test successful login
        @Test
        void testLoginUser() {

            LoginRequest request = new LoginRequest();
            request.setEmail("asha@gmail.com");
            request.setPassword("Test@123");

            User user = new User();
            user.setName("Asha");
            user.setEmail("asha@gmail.com");
            user.setPassword("encryptedPassword");

            when(userRepository.findByEmail("asha@gmail.com"))
                    .thenReturn(Optional.of(user));

            when(passwordEncoder.matches(
                    "Test@123", "encryptedPassword"))
                    .thenReturn(true);

            when(jwtService.generateToken("asha@gmail.com"))
                    .thenReturn("test-jwt-token");

            AuthResponse response = authService.login(request);

            assertNotNull(response);
            assertEquals("test-jwt-token", response.getToken());
            assertEquals("asha@gmail.com", response.getEmail());
            assertEquals("Asha", response.getName());

            verify(passwordEncoder).matches(
                    "Test@123", "encryptedPassword");

            verify(jwtService).generateToken("asha@gmail.com");
        }

        // Test login with invalid email
        @Test
        void testLoginInvalidEmail() {

            LoginRequest request = new LoginRequest();
            request.setEmail("wrong@gmail.com");
            request.setPassword("Test@123");

            when(userRepository.findByEmail("wrong@gmail.com"))
                    .thenReturn(Optional.empty());

            assertThrows(RuntimeException.class,
                    () -> authService.login(request));

            verify(passwordEncoder, never())
                    .matches(anyString(), anyString());
        }

        // Test login with incorrect password
        @Test
        void testLoginInvalidPassword() {

            LoginRequest request = new LoginRequest();
            request.setEmail("asha@gmail.com");
            request.setPassword("WrongPassword");

            User user = new User();
            user.setName("Asha");
            user.setEmail("asha@gmail.com");
            user.setPassword("encryptedPassword");

            when(userRepository.findByEmail("asha@gmail.com"))
                    .thenReturn(Optional.of(user));

            when(passwordEncoder.matches(
                    "WrongPassword", "encryptedPassword"))
                    .thenReturn(false);

            assertThrows(RuntimeException.class,
                    () -> authService.login(request));

            verify(jwtService, never()).generateToken(anyString());
        }
    }

