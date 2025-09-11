package org.hotel.booker.service.impl;

import org.hotel.booker.model.*;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.HotelRepository;
import org.hotel.booker.repository.RoomAvailabilityRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.exception.InvalidStatusException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataMongoTest
@Import({BookingServiceImpl.class, RoomAvailabilityServiceImpl.class,})
public class BookingServiceImplIntegrationTest {

    private final BookingServiceImpl bookingService;
    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;

    private final RoomTypeRepository roomTypeRepository;
    private final RoomAvailabilityRepository roomAvailabilityRepository;
    private final RoomAvailabilityServiceImpl roomAvailabilityService;

    private final MongoTemplate mongoTemplate;

    @Autowired
    public BookingServiceImplIntegrationTest(BookingServiceImpl bookingService,
                                             BookingRepository bookingRepository,
                                             HotelRepository hotelRepository,
                                             RoomTypeRepository roomTypeRepository,
                                             RoomAvailabilityRepository roomAvailabilityRepository,
                                             RoomAvailabilityServiceImpl roomAvailabilityService,
                                             MongoTemplate mongoTemplate) { // Оставляем только это
        this.bookingService = bookingService;
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomAvailabilityRepository = roomAvailabilityRepository;
        this.mongoTemplate = mongoTemplate;
        this.roomAvailabilityService = roomAvailabilityService;
    }

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        roomTypeRepository.deleteAll();
        hotelRepository.deleteAll();
        roomAvailabilityRepository.deleteAll();
    }

    @Test
    void confirmBooking_ShouldChangeStatusToConfirmed_WhenBookingIsPending() {
        Hotel hotel1 = new Hotel();
        hotel1.setName("Grand Hyatt");
        hotel1.setAddress("123 Luxury Ave, New York, NY");
        hotel1.setDescription("A premium hotel in the heart of the city.");
        hotel1.setStatus(HotelStatus.ACTIVE);
        hotelRepository.save(hotel1);
        RoomType standardType = createRoomType(hotel1, "Standard Room", new BigDecimal("150.00"), 2);
        roomAvailabilityService.createInitialAvailabilityForRoomType(standardType.getId(), standardType.getHotelId(), 3);

        LocalDate today = LocalDate.now();
        String uniqueIdempotencyKey = "test-key-" + System.currentTimeMillis();
        String userId = "user-123-mock";
        Booking booking = bookingService.createBooking("user-123-mock", standardType.getId(), today.plusDays(10), today.plusDays(12), uniqueIdempotencyKey);

        bookingService.confirmBooking(booking.getId(), userId);

        Booking checkBooking = bookingService.getBookingById(booking.getId(), userId);
        assertEquals(BookingStatus.CONFIRMED, checkBooking.getStatus());

        List<RoomAvailability> availabilities = roomAvailabilityRepository
                .findByRoomTypeIdAndDateBetween(standardType.getId(), today.plusDays(10), today.plusDays(11));

        for (RoomAvailability availability : availabilities) {
            assertEquals(1, availability.getBookedCount(),
                    "Booked count should be 1 for date: " + availability.getDate());
        }
    }

    @Test
    void confirmBooking_shouldThrowInvalidStatusException_whenBookingIsNotPending() {
        Hotel hotel1 = new Hotel();
        hotel1.setName("Grand Hyatt");
        hotel1.setAddress("123 Luxury Ave, New York, NY");
        hotel1.setDescription("A premium hotel in the heart of the city.");
        hotel1.setStatus(HotelStatus.ACTIVE);
        hotelRepository.save(hotel1);
        String userId = "user-123-mock";
        RoomType standardType = createRoomType(hotel1, "Standard Room", new BigDecimal("150.00"), 2);
        roomAvailabilityService.createInitialAvailabilityForRoomType(standardType.getId(), standardType.getHotelId(), 3);

        LocalDate today = LocalDate.now();
        String uniqueIdempotencyKey = "test-key-" + System.currentTimeMillis();
        Booking booking = bookingService.createBooking("user-123-mock", standardType.getId(), today.plusDays(10), today.plusDays(12), uniqueIdempotencyKey);

        bookingService.confirmBooking(booking.getId(), userId);

        assertThrows(InvalidStatusException.class, () -> {
            bookingService.confirmBooking(booking.getId(), userId);
        });
    }

    private RoomType createRoomType(Hotel hotel, String name, BigDecimal cost, int capacity) {
        RoomType type = new RoomType();
        type.setHotelId(hotel.getId());
        type.setName(name);
        type.setBaseCost(cost);
        type.setCapacity(capacity);
        return roomTypeRepository.save(type);
    }

}