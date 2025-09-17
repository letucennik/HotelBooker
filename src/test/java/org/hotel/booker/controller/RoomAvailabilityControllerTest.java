package org.hotel.booker.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RoomAvailabilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Тест 1: Доступ без аутентификации → 401
    @Test
    void getAvailability_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/h1/room-types/rt1/availability")
                        .param("startDate", "2024-01-10")
                        .param("endDate", "2024-01-15"))
                .andExpect(status().isUnauthorized());
    }

    // Тест 2: Обычный пользователь → 403
    @Test
    @WithMockUser(username = "user", roles = "USER")
    void getAvailability_WithUserRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/h1/room-types/rt1/availability")
                        .param("startDate", "2024-01-10")
                        .param("endDate", "2024-01-15"))
                .andExpect(status().isForbidden());
    }

    // Тест 3: Админ → 200 OK
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void getAvailability_WithAdminRole_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/h1/room-types/rt1/availability")
                        .param("startDate", "2024-01-10")
                        .param("endDate", "2024-01-15"))
                .andExpect(status().isOk());
    }

    // Тест 4: Проверка availability check endpoint
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void checkAvailability_WithAdminRole_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/h1/room-types/rt1/availability/check")
                        .param("startDate", "2024-01-10")
                        .param("endDate", "2024-01-15"))
                .andExpect(status().isOk());
    }
}