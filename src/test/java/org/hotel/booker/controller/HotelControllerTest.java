package org.hotel.booker.controller;


import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class HotelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getHotels_WithoutToken_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/v1/hotels"))
                .andExpect(status().isOk());
    }

    @Test
    void createHotel_WithoutToken_ShouldReturnUnauthorized() throws Exception {
        String hotelJson = """
                {
                    "name": "Test Hotel",
                    "address": "Test Address",
                    "description": "Test Description"
                }
                """;

        mockMvc.perform(post("/api/v1/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hotelJson))
                .andExpect(status().isUnauthorized());
    }


    @Test
    @WithMockUser(roles = "USER")
    void createHotel_WithUserRole_ShouldReturnForbidden() throws Exception {
        String hotelJson = """
                {
                    "name": "Test Hotel",
                    "address": "Test Address",
                    "description": "Test Description"
                }
                """;

        mockMvc.perform(post("/api/v1/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hotelJson))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createHotel_WithAdminRole_ShouldReturnCreated() throws Exception {
        String hotelJson = """
                {
                    "name": "Test Hotel",
                    "address": "Test Address",
                    "description": "Test Description"
                }
                """;

        mockMvc.perform(post("/api/v1/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(hotelJson))
                .andExpect(status().isCreated());
    }

    @Test
    void getHotelById_WithNonExistentId_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/{id}", "non-existent-id"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createHotel_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        String invalidHotelJson = """
                {
                    "name": "",  // пустое имя
                    "address": "Test Address"
                }
                """;

        mockMvc.perform(post("/api/v1/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidHotelJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchHotels_WithQuery_ShouldReturnResults() throws Exception {
        String query = "Test";

        mockMvc.perform(get("/api/v1/hotels?search={query}", query))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }
}
