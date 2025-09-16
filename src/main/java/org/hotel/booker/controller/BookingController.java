package org.hotel.booker.controller;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.controller.dto.CreateBookingRequest;
import org.hotel.booker.controller.dto.ErrorResponse;
import org.hotel.booker.model.Booking;
import org.hotel.booker.service.BookingService;
import org.hotel.booker.service.exception.InvalidStatusException;
import org.hotel.booker.service.exception.PermissionDeniedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestHeader(value = "X-Idempotency-Key", required = true) String idempotencyKey,
            @RequestBody CreateBookingRequest bookingRequest,
            Authentication authentication) {

        String userId = authentication.getName();

        Booking booking = bookingService.createBooking(
                userId,
                bookingRequest.getRoomTypeId(),
                bookingRequest.getCheckInDate(),
                bookingRequest.getCheckOutDate(),
                idempotencyKey
        );

        return new ResponseEntity<>(booking, HttpStatus.CREATED);
    }

    @PostMapping("/{bookingId}/simulate-payment")
    public ResponseEntity<Booking> simulatePayment(@PathVariable String bookingId, Authentication authentication) {
        String currentUserId = authentication.getName();
        Booking confirmedBooking = bookingService.confirmBooking(bookingId, currentUserId);
        return ResponseEntity.ok(confirmedBooking);
    }

    @GetMapping
    public ResponseEntity<Page<Booking>> getMyBookings(@PageableDefault(size = 10, sort = "checkInDate") Pageable pageable, Authentication authentication) {
        String currentUserId = authentication.getName();
        Page<Booking> bookings = bookingService.findBookingsByUser(currentUserId, pageable);
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<Booking> getBookingById(@PathVariable String bookingId, Authentication authentication) {
        String currentUserId = authentication.getName();
        Booking booking = bookingService.getBookingById(bookingId, currentUserId);
        return ResponseEntity.ok(booking);
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable String bookingId, Authentication authentication) {
        String currentUserId = authentication.getName();
        bookingService.cancelBooking(bookingId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InvalidStatusException.class)
    public ErrorResponse handleInvalidStatus(InvalidStatusException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(PermissionDeniedException.class)
    public ErrorResponse handlePermissionDeniedException(PermissionDeniedException ex) {
        return new ErrorResponse(ex.getMessage());
    }

}