package org.hotel.booker.controller;

import org.hotel.booker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void cleanup() {
        userRepository.deleteAll();
    }

    @Test
    void register_ShouldReturnJwtToken() throws Exception {
        String uniqueUsername = "testuser-" + System.currentTimeMillis();
        String requestBody = String.format("""
                {
                    "username": "%s",
                    "password": "password123",
                    "email": "test@example.com"
                }
                """, uniqueUsername);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andReturn();
    }

    @Test
    void login_ShouldReturnJwtToken() throws Exception {
        String uniqueUsername = "loginuser-" + System.currentTimeMillis();

        String registerBody = String.format("""
                {
                    "username": "%s",
                    "password": "password123",
                    "email": "login@example.com"
                }
                """, uniqueUsername);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody));

        String loginBody = String.format("""
                {
                    "username": "%s",
                    "password": "password123"
                }
                """, uniqueUsername);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists());
    }
}
