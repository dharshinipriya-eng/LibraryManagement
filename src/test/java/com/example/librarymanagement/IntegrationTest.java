package com.example.librarymanagement;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import static org.junit.jupiter.api.Assertions.*;

        import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
        import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "JWT_SECRET=ThisIsMyVeryStrongSecretKeyForJWTTesting123456789",
        "spring.mongodb.uri=mongodb://localhost:27017/library_test"
})
@AutoConfigureMockMvc
@Testcontainers
class LibraryManagementIntegrationTest {

    @Container
    static MongoDBContainer mongoDBContainer =
            new MongoDBContainer("mongo:7.0");

    @DynamicPropertySource
    static void configureMongoDB(DynamicPropertyRegistry registry) {

        registry.add(
                "spring.data.mongodb.uri",
                mongoDBContainer::getReplicaSetUrl
        );

        // Also supports configurations using the Boot 4 property name.
        registry.add(
                "spring.mongodb.uri",
                mongoDBContainer::getReplicaSetUrl
        );
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void testCompleteLibraryManagementFlow() throws Exception {

        // --------------------------------
        // STEP 1: REGISTER USER
        // --------------------------------

        String registerJson = """
                {
                    "name": "Asha",
                    "email": "asha.integration@gmail.com",
                    "password": "password123"
                }
                """;

        MvcResult registerResult = mockMvc.perform(
                        post("/api/auth/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(registerJson)
                )
                .andExpect(status().isOk())
                .andReturn();

        System.out.println("USER REGISTRATION SUCCESSFUL");


        // --------------------------------
        // STEP 2: LOGIN USER
        // --------------------------------

        String loginJson = """
                {
                    "email": "asha.integration@gmail.com",
                    "password": "password123"
                }
                """;

        MvcResult loginResult = mockMvc.perform(
                        post("/api/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(loginJson)
                )
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginResponse = objectMapper.readTree(
                loginResult.getResponse().getContentAsString()
        );

        String token = loginResponse.get("token").asText();

        assertNotNull(token);
        assertFalse(token.isBlank());

        System.out.println("USER LOGIN SUCCESSFUL");


        // --------------------------------
        // STEP 3: ADD BOOK
        // --------------------------------

        String bookJson = """
                {
                    "title": "Clean Code",
                    "author": "Robert C. Martin"
                }
                """;

        MvcResult addBookResult = mockMvc.perform(
                        post("/api/books")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(bookJson)
                )
                .andExpect(status().is2xxSuccessful())
                .andReturn();

        JsonNode bookResponse = objectMapper.readTree(
                addBookResult.getResponse().getContentAsString()
        );

        String bookId = bookResponse.get("id").asText();

        assertNotNull(bookId);
        assertFalse(bookId.isBlank());

        System.out.println("BOOK ADDED SUCCESSFULLY");


        // --------------------------------
        // STEP 4: BORROW BOOK
        // --------------------------------

        mockMvc.perform(
                        post("/api/books/" + bookId + "/borrow")
                                .param("member", "Asha")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().is2xxSuccessful());

        System.out.println("BOOK BORROWED SUCCESSFULLY");


        // Verify borrowed book
        mockMvc.perform(
                        get("/api/books/" + bookId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.borrowedBy").value("Asha"));


        // --------------------------------
        // STEP 5: RETURN BOOK
        // --------------------------------

        mockMvc.perform(
                        post("/api/books/" + bookId + "/return")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(status().is2xxSuccessful());

        System.out.println("BOOK RETURNED SUCCESSFULLY");


        // --------------------------------
        // STEP 6: VERIFY RETURNED BOOK
        // --------------------------------

        mockMvc.perform(
                        get("/api/books/" + bookId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.author")
                        .value("Robert C. Martin"))
                .andExpect(jsonPath("$.borrowedBy").doesNotExist());

        System.out.println("COMPLETE INTEGRATION FLOW SUCCESSFUL");
    }
}
