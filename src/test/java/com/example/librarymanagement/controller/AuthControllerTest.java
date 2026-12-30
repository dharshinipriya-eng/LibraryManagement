
package com.example.librarymanagement.controller;

import com.example.librarymanagement.configuration.SecurityConfiguration;
import com.example.librarymanagement.dto.AuthResponse;
import com.example.librarymanagement.dto.LoginRequest;
import com.example.librarymanagement.dto.RegisterRequest;
import com.example.librarymanagement.service.AuthService;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;

import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.example.librarymanagement.configuration.JwtService;
@WebMvcTest(AuthController.class)
@Import(SecurityConfiguration.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private AuthService authService;


    // Registration test
    @Test
    void testRegister() throws Exception {

        RegisterRequest request = new RegisterRequest();

        request.setName("Asha");
        request.setEmail("asha@gmail.com");
        request.setPassword("password123");

        AuthResponse response = new AuthResponse(
                "sample-jwt-token",
                "Registration successful",
                "asha@gmail.com",
                "Asha"
        );

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("sample-jwt-token"))
                .andExpect(jsonPath("$.email").value("asha@gmail.com"))
                .andExpect(jsonPath("$.name").value("Asha"));
    }


    // Login test
    @Test
    void testLogin() throws Exception {

        LoginRequest request = new LoginRequest();

        request.setEmail("asha@gmail.com");
        request.setPassword("password123");

        AuthResponse response = new AuthResponse(
                "sample-jwt-token",
                "Login successful",
                "asha@gmail.com",
                "Asha"
        );

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("sample-jwt-token"))
                .andExpect(jsonPath("$.email").value("asha@gmail.com"))
                .andExpect(jsonPath("$.name").value("Asha"));
    }
}
