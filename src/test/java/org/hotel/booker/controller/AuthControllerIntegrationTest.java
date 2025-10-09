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

    @Test
    void register_WithDuplicateUsername_ShouldReturnBadRequest() throws Exception {
        String username = "duplicateUser";
        String body = String.format("""
                {
                    "username": "%s",
                    "password": "password123",
                    "email": "dup@example.com"
                }
                """, username);

        // первая регистрация
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        // повторная регистрация с тем же username
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_WithWrongPassword_ShouldReturnUnauthorized() throws Exception {
        String username = "wrongpass-" + System.currentTimeMillis();
        String registerBody = String.format("""
                {
                    "username": "%s",
                    "password": "password123",
                    "email": "wp@example.com"
                }
                """, username);

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerBody));

        String loginBody = String.format("""
                {
                    "username": "%s",
                    "password": "wrongpassword"
                }
                """, username);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void login_WithNonExistentUser_ShouldReturnUnauthorized() throws Exception {
        String loginBody = """
                {
                    "username": "no_such_user",
                    "password": "anypass"
                }
                """;

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isUnauthorized()); // или isNotFound() если оборачиваешь UsernameNotFoundException
    }


}
