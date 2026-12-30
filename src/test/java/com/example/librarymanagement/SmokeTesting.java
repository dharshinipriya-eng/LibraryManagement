package com.example.librarymanagement;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.example.librarymanagement.service.AuthService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "JWT_SECRET=ThisIsMyVeryStrongSecretKeyForJWTTesting123456789",
        "spring.mongodb.uri=mongodb://localhost:27017/library_test"
})
@AutoConfigureMockMvc
class SmokeTesting {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void applicationStartsSuccessfully() {
        // If the context starts, this test passes.
    }

    @Test
    void registrationApiResponds() throws Exception {

        when(authService.register(any()))
                .thenReturn(new com.example.librarymanagement.dto.AuthResponse(
                        "test-token",
                        "Registration successful",
                        "smoke@gmail.com",
                        "Smoke User"
                ));

        String request = """
                {
                    "name": "Smoke User",
                    "email": "smoke@gmail.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());
    }

    @Test
    void loginApiResponds() throws Exception {

        when(authService.login(any()))
                .thenReturn(new com.example.librarymanagement.dto.AuthResponse(
                        "test-token",
                        "Login successful",
                        "smoke@gmail.com",
                        "Smoke User"
                ));

        String request = """
                {
                    "email": "smoke@gmail.com",
                    "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk());
    }

    @Test
    void bookListApiResponds() throws Exception {

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk());
    }

    @Test
    void bookSearchApiResponds() throws Exception {

        mockMvc.perform(get("/api/books/search")
                        .param("title", "Clean"))
                .andExpect(status().isOk());
    }
}
