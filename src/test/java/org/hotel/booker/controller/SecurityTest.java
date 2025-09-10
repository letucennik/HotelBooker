package org.hotel.booker.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void accessToProtectedEndpoint_WithoutToken_ShouldReturnUnauthorised() throws Exception {
        mockMvc.perform(get("/api/v1/bookings")) // Любой защищенный эндпоинт
                .andExpect(status().isUnauthorized()); // Ожидаем 401 ошибку
    }

    @Test
    void accessToPublicEndpoint_WithoutToken_ShouldReturnOk() throws Exception {
        String uniqueUsername = "testuser-" + System.currentTimeMillis();
        String registerRequestBody = String.format("""
                {
                    "username": "%s",
                    "password": "password123",
                    "email": "test-public@example.com"
                }
                """, uniqueUsername); // Подставляем уникальное имя

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON) // Важно: указываем Content-Type
                        .content(registerRequestBody)) // Передаем тело запроса
                .andExpect(status().isOk()); // Ожидаем 200 OK
    }
}
