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
import org.springframework.web.bind.annotation.*;

/**
 * REST контроллер для управления бронированиями.
 * Все операции выполняются от лица аутентифицированного пользователя.
 */
@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    /**
     * Создает новое бронирование для текущего пользователя.
     *
     * @param DTO с данными для бронирования.
     * @return Ответ 201 Created с созданным бронированием.
     */
    @PostMapping
    public ResponseEntity<Booking> createBooking(
            // Представим, что userId мы получаем из токена аутентификации
            // @AuthenticationPrincipal UserPrincipal principal,

            // Ключ идемпотентности принимаем из заголовка
            @RequestHeader(value = "X-Idempotency-Key", required = true) String idempotencyKey,

            // Данные для бронирования передаем в теле запроса
            @RequestBody CreateBookingRequest bookingRequest) {

        // String userId = principal.getId(); // Пример получения userId
        String userId = "temp-user-id"; // Временная заглушка

        Booking booking = bookingService.createBooking(
                userId,
                bookingRequest.getRoomTypeId(),
                bookingRequest.getCheckInDate(),
                bookingRequest.getCheckOutDate(),
                idempotencyKey // <-- Передаем ключ в сервис
        );

        return new ResponseEntity<>(booking, HttpStatus.CREATED);
    }

    @PostMapping("/{bookingId}/simulate-payment")
    public ResponseEntity<Booking> simulatePayment(@PathVariable String bookingId) {
        // TODO: Добавить проверку прав! (что текущий пользователь - владелец брони)
        Booking confirmedBooking = bookingService.confirmBooking(bookingId);
        return ResponseEntity.ok(confirmedBooking);
    }

    /**
     * Получает постраничный список бронирований текущего пользователя.
     *
     * @param pageable Параметры пагинации.
     * @return Страница с бронированиями.
     */
    @GetMapping
    public ResponseEntity<Page<Booking>> getMyBookings(@PageableDefault(size = 10, sort = "checkInDate") Pageable pageable) {
        String currentUserId = getCurrentUserId();
        Page<Booking> bookings = bookingService.findBookingsByUser(currentUserId, pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Получает конкретное бронирование по ID.
     * Выполняет проверку, что бронирование принадлежит текущему пользователю.
     *
     * @param bookingId ID бронирования.
     * @return Данные бронирования.
     */
    @GetMapping("/{bookingId}")
    public ResponseEntity<Booking> getBookingById(@PathVariable String bookingId) {
        String currentUserId = getCurrentUserId();
        Booking booking = bookingService.getBookingById(bookingId);

        // КРИТИЧЕСКИ ВАЖНАЯ ПРОВЕРКА БЕЗОПАСНОСТИ!
        if (!booking.getUserId().equals(currentUserId)) {
            throw new PermissionDeniedException("You do not have permission to view this booking.");
        }

        return ResponseEntity.ok(booking);
    }

    /**
     * Отменяет бронирование.
     * Используется POST, так как это действие, меняющее состояние ресурса.
     *
     * @param bookingId ID бронирования для отмены.
     * @return Ответ 204 No Content.
     */
    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable String bookingId) {
        // Сервисный метод уже содержит проверку прав доступа, поэтому здесь она не дублируется.
        String currentUserId = getCurrentUserId();
        bookingService.cancelBooking(bookingId, currentUserId);
        return ResponseEntity.noContent().build();
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(InvalidStatusException.class)
    public ErrorResponse handleInvalidStatus(InvalidStatusException ex) {
        return new ErrorResponse(ex.getMessage());
    }

    /**
     * Вспомогательный метод-заглушка для имитации получения ID текущего пользователя.
     * В реальном приложении здесь будет логика работы с Spring Security.
     * Например:
     * Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
     * UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
     * return principal.getId();
     *
     * @return ID пользователя-заглушки.
     */
    private String getCurrentUserId() {
        // !! ЗАГЛУШКА !! Заменить на реальную логику аутентификации.
        return "user-123-mock";
    }
}