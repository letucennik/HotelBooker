package org.hotel.booker.controller;

import org.hotel.booker.model.Hotel;
import org.hotel.booker.model.HotelStatus;
import org.hotel.booker.model.Room;
import org.hotel.booker.model.RoomStatus;
import org.hotel.booker.repository.HotelRepository;
import org.hotel.booker.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RoomControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RoomRepository roomRepository;

    private String testHotelId;
    private String testRoomId;

    @BeforeEach
    void setUp() {
        // Очищаем базу
        roomRepository.deleteAll();
        hotelRepository.deleteAll();

        // Создаем тестовый отель
        Hotel hotel = new Hotel();
        hotel.setName("Test Hotel");
        hotel.setStatus(HotelStatus.ACTIVE);
        Hotel savedHotel = hotelRepository.save(hotel);
        testHotelId = savedHotel.getId();

        // Создаем тестовую комнату
        Room room = new Room();
        room.setName("Test Room");
        room.setHotelId(testHotelId);
        room.setRoomStatus(RoomStatus.AVAILABLE);
        Room savedRoom = roomRepository.save(room);
        testRoomId = savedRoom.getId();
    }

    // Тест 1: Просмотр комнат доступен всем
    @Test
    void getRoomsForHotel_WithoutAuth_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/{hotelId}/rooms", testHotelId))
                .andExpect(status().isOk());
    }

    // Тест 2: Создание комнаты без прав админа → 403
    @Test
    @WithMockUser(username = "user", roles = "USER")
    void createRoom_WithUserRole_ShouldReturnForbidden() throws Exception {
        String roomJson = """
                {
                    "name": "Test Room",
                    "roomStatus": "AVAILABLE"
                }
                """;

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/rooms", testHotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson))
                .andExpect(status().isForbidden());
    }

    // Тест 3: Создание комнаты с правами админа → 201
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void createRoom_WithAdminRole_ShouldReturnCreated() throws Exception {
        String roomJson = """
                {
                    "name": "New Test Room",
                    "roomStatus": "AVAILABLE",
                    "description": "Test Description"
                }
                """;

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/rooms", testHotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Test Room"))
                .andExpect(jsonPath("$.hotelId").value(testHotelId));
    }

    // Тест 4: Обновление комнаты без прав админа → 403
    @Test
    @WithMockUser(username = "user", roles = "USER")
    void updateRoom_WithUserRole_ShouldReturnForbidden() throws Exception {
        String roomJson = """
                {"name": "Updated Room"}""";

        mockMvc.perform(put("/api/v1/hotels/{hotelId}/rooms/{roomId}", testHotelId, testRoomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(roomJson))
                .andExpect(status().isForbidden());
    }

    // Тест 5: Удаление комнаты без прав админа → 403
    @Test
    @WithMockUser(username = "user", roles = "USER")
    void deleteRoom_WithUserRole_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/hotels/{hotelId}/rooms/{roomId}", testHotelId, testRoomId))
                .andExpect(status().isForbidden());
    }

    // Тест 7: Удаление комнаты с правами админа → 204
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void deleteRoom_WithAdminRole_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/hotels/{hotelId}/rooms/{roomId}", testHotelId, testRoomId))
                .andExpect(status().isNoContent());
    }

    // Тест 8: Просмотр конкретной комнаты без аутентификации → 200
    @Test
    void getRoomById_WithoutAuth_ShouldReturnOk() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/{hotelId}/rooms/{roomId}", testHotelId, testRoomId))
                .andExpect(status().isOk());
    }
}