
package com.example.librarymanagement.service;

import com.example.librarymanagement.configuration.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "JWT_SECRET=ThisIsMyVeryStrongSecretKeyForJWTTesting123456789"
})
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    // Test 1: Generate JWT token
    @Test
    void testGenerateToken() {

        String email = "asha@gmail.com";

        String token = jwtService.generateToken(email);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // Test 2: Extract email from JWT token
    @Test
    void testExtractEmail() {

        String email = "asha@gmail.com";

        String token = jwtService.generateToken(email);

        String extractedEmail = jwtService.extractEmail(token);

        assertEquals(email, extractedEmail);
    }

    // Test 3: Validate a valid JWT token
    @Test
    void testValidateValidToken() {

        String email = "asha@gmail.com";

        String token = jwtService.generateToken(email);

        boolean result = jwtService.validateToken(token);

        assertTrue(result);
    }

    // Test 4: Validate an invalid JWT token
    @Test
    void testValidateInvalidToken() {

        String token = "invalid.jwt.token";

        boolean result = jwtService.validateToken(token);

        assertFalse(result);
    }

    // Test 5: Extract email from invalid token
    @Test
    void testExtractEmailFromInvalidToken() {

        String token = "invalid.jwt.token";

        assertThrows(
                Exception.class,
                () -> jwtService.extractEmail(token)
        );
    }
}
