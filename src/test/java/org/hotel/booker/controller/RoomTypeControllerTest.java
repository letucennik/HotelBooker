package org.hotel.booker.controller;

import org.hotel.booker.model.Hotel;
import org.hotel.booker.model.HotelStatus;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.HotelRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RoomTypeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    private String hotelId;
    private String roomTypeId;

    @BeforeEach
    void setUp() {
        roomTypeRepository.deleteAll();
        hotelRepository.deleteAll();

        // создаём тестовый отель
        Hotel hotel = new Hotel();
        hotel.setName("Test Hotel");
        hotel.setAddress("Test Address");
        hotel.setStatus(HotelStatus.ACTIVE);
        Hotel savedHotel = hotelRepository.save(hotel);
        hotelId = savedHotel.getId();

        // создаём тестовый roomType
        RoomType rt = new RoomType();
        rt.setHotelId(hotelId);
        rt.setName("Standard Room");
        rt.setCapacity(2);
        rt.setBaseCost(new BigDecimal("100.00"));
        RoomType savedRoomType = roomTypeRepository.save(rt);
        roomTypeId = savedRoomType.getId();
    }

    @Test
    @WithMockUser(username = "user1", authorities = "ROLE_ADMIN")
    void createRoomTypeForHotel_ShouldReturnCreated() throws Exception {
        String json = """
                {
                  "name": "Deluxe",
                  "capacity": 3,
                  "baseCost": 150.00
                }
                """;

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/room-types", hotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is("Deluxe")))
                .andExpect(jsonPath("$.capacity", is(3)))
                .andExpect(jsonPath("$.baseCost", is(150.00)));
    }

    @Test
    @WithMockUser(username = "user2", authorities = "ROLE_USER")
    void getRoomTypesForHotel_ShouldReturnList() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/{hotelId}/room-types", hotelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(roomTypeId)))
                .andExpect(jsonPath("$[0].name", is("Standard Room")));
    }

    @Test
    @WithMockUser(username = "user3", authorities = "ROLE_USER")
    void getRoomTypeById_ShouldReturnRoomType() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, roomTypeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(roomTypeId)))
                .andExpect(jsonPath("$.name", is("Standard Room")));
    }

    @Test
    @WithMockUser(username = "admin1", authorities = "ROLE_ADMIN")
    void updateRoomType_ShouldReturnUpdated() throws Exception {
        String json = """
                {
                  "name": "Updated Room",
                  "capacity": 4,
                  "baseCost": 180.00
                }
                """;

        mockMvc.perform(put("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, roomTypeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Room")))
                .andExpect(jsonPath("$.capacity", is(4)))
                .andExpect(jsonPath("$.baseCost", is(180.00)));
    }

    @Test
    @WithMockUser(username = "admin2", authorities = "ROLE_ADMIN")
    void deleteRoomType_ShouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, roomTypeId))
                .andExpect(status().isNoContent());

        // проверяем, что реально удалился
        assertFalse(roomTypeRepository.findById(roomTypeId).isPresent());
    }

    @Test
    @WithMockUser(username = "user4", authorities = "ROLE_USER")
    void updateRoomType_AsUser_ShouldReturnForbidden() throws Exception {
        String json = """
                {
                  "name": "Forbidden Update",
                  "capacity": 10,
                  "baseCost": 500.00
                }
                """;

        mockMvc.perform(put("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, roomTypeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user5", authorities = "ROLE_USER")
    void deleteRoomType_AsUser_ShouldReturnForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, roomTypeId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user6", authorities = "ROLE_USER")
    void getRoomTypeById_NotFound_ShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, "nonexistent-id"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin1", authorities = "ROLE_ADMIN")
    void createRoomType_WithBlankName_ShouldReturnBadRequest() throws Exception {
        String json = """
                {
                  "name": "",
                  "capacity": 2,
                  "baseCost": 100.00
                }
                """;

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/room-types", hotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin2", authorities = "ROLE_ADMIN")
    void createRoomType_WithNegativeCapacity_ShouldReturnBadRequest() throws Exception {
        String json = """
                {
                  "name": "Bad Room",
                  "capacity": -1,
                  "baseCost": 50.00
                }
                """;

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/room-types", hotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin3", authorities = "ROLE_ADMIN")
    void createRoomType_WithNegativeBaseCost_ShouldReturnBadRequest() throws Exception {
        String json = """
                {
                  "name": "Cheap Room",
                  "capacity": 2,
                  "baseCost": -100.00
                }
                """;

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/room-types", hotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin1", authorities = "ROLE_ADMIN")
    void createRoomType_WithMismatchedHotelIdInBody_ShouldUsePathHotelId() throws Exception {
        String fakeHotelId = "some-other-hotel-id";

        String json = String.format("""
                {
                  "hotelId": "%s",
                  "name": "Mismatched Room",
                  "capacity": 2,
                  "baseCost": 120.00
                }
                """, fakeHotelId);

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/room-types", hotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.hotelId", is(hotelId))) // ✅ берётся из path
                .andExpect(jsonPath("$.name", is("Mismatched Room")));
    }

    @Test
    @WithMockUser(username = "admin2", authorities = "ROLE_ADMIN")
    void updateRoomType_WithMismatchedHotelIdInBody_ShouldUsePathHotelId() throws Exception {
        String fakeHotelId = "wrong-hotel-id";

        String json = String.format("""
                {
                  "hotelId": "%s",
                  "name": "Fixed HotelId Room",
                  "capacity": 3,
                  "baseCost": 200.00
                }
                """, fakeHotelId);

        mockMvc.perform(put("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, roomTypeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hotelId", is(hotelId))) // ✅ принудительно заменён
                .andExpect(jsonPath("$.name", is("Fixed HotelId Room")));
    }

    @Test
    void createRoomType_WithoutAuth_ShouldReturnUnauthorized() throws Exception {
        String json = """
                {
                  "name": "Unauthorized Room",
                  "capacity": 2,
                  "baseCost": 100.00
                }
                """;

        mockMvc.perform(post("/api/v1/hotels/{hotelId}/room-types", hotelId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized()); // ✅ 401
    }

    @Test
    @WithMockUser(username = "user1", authorities = "ROLE_USER")
    void getRoomTypesForHotel_WhenEmpty_ShouldReturnEmptyList() throws Exception {
        // создаём новый отель без room types
        Hotel emptyHotel = new Hotel();
        emptyHotel.setName("Empty Hotel");
        emptyHotel.setAddress("Nowhere");
        emptyHotel.setStatus(HotelStatus.ACTIVE);
        String emptyHotelId = hotelRepository.save(emptyHotel).getId();

        // выполняем запрос
        mockMvc.perform(get("/api/v1/hotels/{hotelId}/room-types", emptyHotelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0))); // ✅ пустой массив
    }

    @Test
    @WithMockUser(username = "user2", authorities = "ROLE_USER")
    void getRoomTypeById_WhenBelongsToAnotherHotel_ShouldReturnNotFound() throws Exception {
        // создаём "чужой" отель
        Hotel otherHotel = new Hotel();
        otherHotel.setName("Other Hotel");
        otherHotel.setAddress("Somewhere else");
        otherHotel.setStatus(HotelStatus.ACTIVE);
        String otherHotelId = hotelRepository.save(otherHotel).getId();

        // создаём roomType в другом отеле
        RoomType foreignRoomType = new RoomType();
        foreignRoomType.setHotelId(otherHotelId);
        foreignRoomType.setName("Foreign Room");
        foreignRoomType.setCapacity(2);
        foreignRoomType.setBaseCost(new BigDecimal("50.00"));
        String foreignRoomTypeId = roomTypeRepository.save(foreignRoomType).getId();

        // пробуем получить его через "наш" hotelId
        mockMvc.perform(get("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}", hotelId, foreignRoomTypeId))
                .andExpect(status().isNotFound()); // ✅ теперь правильно 404
    }

    
}
