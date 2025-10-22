package org.hotel.booker.service;

import org.hotel.booker.model.Booking;
import org.hotel.booker.model.BookingStatus;
import org.hotel.booker.model.RoomAvailability;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.RoomAvailabilityRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.exception.BookingFailedException;
import org.hotel.booker.service.impl.BookingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {

    @Mock
    private MongoTemplate mongoTemplate;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomAvailabilityRepository availabilityRepository;
    @Mock
    private RoomTypeRepository roomTypeRepository;

    @InjectMocks
    private BookingServiceImpl bookingService;

    private RoomType testRoomType;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        testRoomType = new RoomType();
        testRoomType.setId("roomType1");
        testRoomType.setHotelId("hotel1");
        testRoomType.setName("Standard Room");
        testRoomType.setBaseCost(new BigDecimal("100.00"));
        testRoomType.setCapacity(2);
    }

    @Test
    void createBooking_ShouldCreateNewBooking_WhenIdempotencyKeyNotUsed() {
        // given
        LocalDate checkIn = LocalDate.of(2024, 1, 10);
        LocalDate checkOut = LocalDate.of(2024, 1, 12);
        when(roomTypeRepository.findById("roomType1")).thenReturn(Optional.of(testRoomType));
        when(bookingRepository.findByIdempotencyKey("unique-key")).thenReturn(Optional.empty());
        when(mongoTemplate.insert(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        // when
        Booking booking = bookingService.createBooking("user1", "roomType1", checkIn, checkOut, "unique-key");

        // then
        assertEquals("user1", booking.getUserId());
        assertEquals(BookingStatus.PENDING_PAYMENT, booking.getStatus());
        assertEquals(new BigDecimal("200.00"), booking.getFinalCost());
    }

    @Test
    void createBooking_ShouldReturnExistingBooking_WhenIdempotencyKeyAlreadyUsed() {
        // given
        Booking existing = new Booking();
        existing.setId("b1");
        existing.setIdempotencyKey("dup-key");
        existing.setUserId("user1");
        when(bookingRepository.findByIdempotencyKey("dup-key")).thenReturn(Optional.of(existing));

        // when
        Booking result = bookingService.createBooking("user1", "roomType1",
                LocalDate.now(), LocalDate.now().plusDays(1), "dup-key");

        // then
        assertEquals(existing, result);
        verify(mongoTemplate, never()).insert(any(Booking.class));
    }

    @Test
    void createBooking_ShouldThrowException_WhenInvalidDates() {
        assertThrows(IllegalArgumentException.class, () ->
                bookingService.createBooking("user1", "roomType1",
                        LocalDate.of(2024, 1, 12),
                        LocalDate.of(2024, 1, 10),
                        "key-invalid"));
    }

    @Test
    void confirmBooking_ShouldChangeStatusToConfirmed_WhenAvailabilityExists() {
        // given
        Booking booking = new Booking();
        booking.setId("b123");
        booking.setUserId("user1");
        booking.setRoomTypeId("roomType1");
        booking.setHotelId("hotel1");
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setCheckInDate(LocalDate.of(2024, 1, 10));
        booking.setCheckOutDate(LocalDate.of(2024, 1, 12));

        when(bookingRepository.findById("b123")).thenReturn(Optional.of(booking));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        // mock update result (2 days modified)
        var updateResult = mock(com.mongodb.client.result.UpdateResult.class);
        when(updateResult.getModifiedCount()).thenReturn(2L);
        when(mongoTemplate.updateMulti(any(), any(), eq(RoomAvailability.class)))
                .thenReturn(updateResult);

        // when
        Booking confirmed = bookingService.confirmBooking("b123", "user1");

        // then
        assertEquals(BookingStatus.CONFIRMED, confirmed.getStatus());
        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void confirmBooking_ShouldThrow_WhenNotEnoughAvailability() {
        Booking booking = new Booking();
        booking.setId("b1");
        booking.setUserId("user1");
        booking.setRoomTypeId("roomType1");
        booking.setCheckInDate(LocalDate.of(2024, 1, 10));
        booking.setCheckOutDate(LocalDate.of(2024, 1, 12));
        booking.setStatus(BookingStatus.PENDING_PAYMENT);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        var updateResult = mock(com.mongodb.client.result.UpdateResult.class);
        when(updateResult.getModifiedCount()).thenReturn(1L);
        when(mongoTemplate.updateMulti(any(), any(), eq(RoomAvailability.class)))
                .thenReturn(updateResult);

        assertThrows(BookingFailedException.class,
                () -> bookingService.confirmBooking("b1", "user1"));
    }

    @Test
    void cancelBooking_ShouldUpdateStatusAndDecreaseBookedCount() {
        Booking booking = new Booking();
        booking.setId("b1");
        booking.setUserId("user1");
        booking.setRoomTypeId("roomType1");
        booking.setCheckInDate(LocalDate.of(2024, 1, 10));
        booking.setCheckOutDate(LocalDate.of(2024, 1, 12));
        booking.setStatus(BookingStatus.CONFIRMED);

        when(bookingRepository.findById("b1")).thenReturn(Optional.of(booking));

        bookingService.cancelBooking("b1", "user1");

        verify(bookingRepository).save(argThat(b -> b.getStatus() == BookingStatus.CANCELLED));
        verify(mongoTemplate).updateMulti(any(), any(), eq(RoomAvailability.class));
    }
}
