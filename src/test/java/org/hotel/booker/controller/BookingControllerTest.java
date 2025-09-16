package org.hotel.booker.controller;


import org.hotel.booker.model.*;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.HotelRepository;
import org.hotel.booker.repository.RoomAvailabilityRepository;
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
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomTypeRepository roomTypeRepository;

    @Autowired
    private RoomAvailabilityRepository roomAvailabilityRepository;

    private String testRoomTypeId;

    @BeforeEach
    void setUp() {
        // Очищаем базу и создаем тестовые данные
        roomTypeRepository.deleteAll();
        hotelRepository.deleteAll();
        bookingRepository.deleteAll();
        roomAvailabilityRepository.deleteAll();

        // Создаем тестовый отель
        Hotel hotel = new Hotel();
        hotel.setName("Test Hotel");
        hotel.setAddress("Test Address");
        hotel.setStatus(HotelStatus.ACTIVE);
        Hotel savedHotel = hotelRepository.save(hotel);

        // Создаем тестовый тип номера
        RoomType roomType = new RoomType();
        roomType.setHotelId(savedHotel.getId());
        roomType.setName("Standard Room");
        roomType.setBaseCost(new BigDecimal("100.00"));
        roomType.setCapacity(2);
        RoomType savedRoomType = roomTypeRepository.save(roomType);

        testRoomTypeId = savedRoomType.getId();

        createRoomAvailabilityForTestRoomType(savedRoomType.getId(), savedHotel.getId());
    }

    @Test
    @WithMockUser(username = "user1", authorities = "ROLE_USER")
    void createBooking_WithValidData_ShouldReturnCreated() throws Exception {
        String bookingJson = String.format("""
                {
                    "roomTypeId": "%s",
                    "checkInDate": "2024-01-15",
                    "checkOutDate": "2024-01-17"
                }
                """, testRoomTypeId);

        mockMvc.perform(post("/api/v1/bookings")
                        .header("X-Idempotency-Key", "test-key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value("user1")) // Проверяем, что бронь привязана к user1
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"));
    }

    @Test
    @WithMockUser(username = "user2", authorities = "ROLE_USER")
    void getBookingById_OfAnotherUser_ShouldReturnForbidden() throws Exception {
        // Создаем бронь от имени user1
        String bookingId = createBookingForUser("user1");

        // user2 пытается получить доступ к брони user1
        mockMvc.perform(get("/api/v1/bookings/{id}", bookingId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user3", authorities = "ROLE_USER")
    void getBookingById_OfOwnBooking_ShouldReturnOk() throws Exception {
        String bookingId = createBookingForUser("user3");

        mockMvc.perform(get("/api/v1/bookings/{id}", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(bookingId))
                .andExpect(jsonPath("$.userId").value("user3"));
    }

    @Test
    @WithMockUser(username = "user4", authorities = "ROLE_USER")
    void getMyBookings_ShouldReturnOnlyUsersBookings() throws Exception {
        // Создаем брони для user4
        createBookingForUser("user4");
        createBookingForUser("user4");

        // Создаем бронь для другого пользователя (не должна отображаться)
        createBookingForUser("other-user");

        mockMvc.perform(get("/api/v1/bookings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].userId").value("user4"))
                .andExpect(jsonPath("$.content[1].userId").value("user4"));
    }

    @Test
    @WithMockUser(username = "user5", authorities = "ROLE_USER")
    void createBooking_WithSameIdempotencyKey_ShouldReturnSameBooking() throws Exception {
        String bookingJson = String.format("""
                {
                    "roomTypeId": "%s",
                    "checkInDate": "2024-01-15",
                    "checkOutDate": "2024-01-17"
                }
                """, testRoomTypeId);

        String idempotencyKey = "same-key-123";

        // Первый запрос
        String response1 = mockMvc.perform(post("/api/v1/bookings")
                        .header("X-Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Второй запрос с тем же ключом
        String response2 = mockMvc.perform(post("/api/v1/bookings")
                        .header("X-Idempotency-Key", idempotencyKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Проверяем, что ответы идентичны
        assertEquals(response1, response2);
    }

    @Test
    @WithMockUser(username = "user6", authorities = "ROLE_USER")
    void cancelBooking_ShouldWork() throws Exception {
        String bookingId = createBookingForUser("user6");

        mockMvc.perform(post("/api/v1/bookings/{id}/cancel", bookingId))
                .andExpect(status().isNoContent());

        // Проверяем, что статус изменился
        mockMvc.perform(get("/api/v1/bookings/{id}", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @WithMockUser(username = "user7", authorities = "ROLE_USER")
    void simulatePayment_ShouldChangeStatusToConfirmed() throws Exception {
        String bookingId = createBookingForUser("user7");

        mockMvc.perform(post("/api/v1/bookings/{id}/simulate-payment", bookingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @WithMockUser(username = "user8", authorities = "ROLE_USER")
    void createBooking_WithInvalidDates_ShouldReturnBadRequest() throws Exception {
        String bookingJson = String.format("""
                {
                    "roomTypeId": "%s",
                    "checkInDate": "2024-01-17", // Дата заезда позже даты выезда
                    "checkOutDate": "2024-01-15"
                }
                """, testRoomTypeId);

        mockMvc.perform(post("/api/v1/bookings")
                        .header("X-Idempotency-Key", "test-key-456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson))
                .andExpect(status().isBadRequest());
    }

    private void createRoomAvailabilityForTestRoomType(String roomTypeId, String hotelId) {
        LocalDate startDate = LocalDate.now();
        for (int i = 0; i < 90; i++) { // На 3 месяца вперед
            LocalDate date = startDate.plusDays(i);

            RoomAvailability availability = new RoomAvailability();
            availability.setRoomTypeId(roomTypeId);
            availability.setHotelId(hotelId);
            availability.setDate(date);
            availability.setTotalCount(10); // 10 номеров всего
            availability.setBookedCount(0); // 0 забронировано

            roomAvailabilityRepository.save(availability);
        }
    }

    private String createBookingForUser(String userId) {
        // Сначала убедимся, что у нас есть тестовый roomType
        if (testRoomTypeId == null) {
            setUp(); // Вызываем setup если он еще не был вызван
        }

        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setRoomTypeId(testRoomTypeId);
        booking.setHotelId(getHotelIdForRoomType(testRoomTypeId)); // Получаем ID отеля из roomType
        booking.setCheckInDate(LocalDate.now().plusDays(3));
        booking.setCheckOutDate(LocalDate.now().plusDays(7));
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setFinalCost(new BigDecimal("200.00"));
        booking.setIdempotencyKey("test-idempotency-" + System.currentTimeMillis());

        return bookingRepository.save(booking).getId();
    }

    // Вспомогательный метод для получения hotelId из roomType
    private String getHotelIdForRoomType(String roomTypeId) {
        return roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new RuntimeException("RoomType not found"))
                .getHotelId();
    }
}
