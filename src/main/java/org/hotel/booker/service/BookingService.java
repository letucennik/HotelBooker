package org.hotel.booker.service;

import org.hotel.booker.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface BookingService {

    Booking createBooking(String userId, String roomTypeId, LocalDate checkInDate, LocalDate checkOutDate, String idempotencyKey);

    void cancelBooking(String bookingId, String currentUserId);

    Booking getBookingById(String bookingId, String currentUserId);

    Page<Booking> findBookingsByUser(String userId, Pageable page);

    boolean isRoomTypeAvailable(String roomTypeId, LocalDate startDate, LocalDate endDate);

    Booking confirmBooking(String bookingId, String currentUserId);
}
