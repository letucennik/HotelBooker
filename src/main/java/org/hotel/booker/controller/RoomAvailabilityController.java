package org.hotel.booker.controller;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.RoomAvailability;
import org.hotel.booker.service.RoomAvailabilityService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Query-only REST контроллер для получения информации о доступности номеров.
 * Этот контроллер не позволяет изменять данные, а только запрашивать их.
 * Путь отражает иерархию: /hotels/{hotelId}/room-types/{roomTypeId}/availability
 */
@RestController
@RequestMapping("/api/v1/hotels/{hotelId}/room-types/{roomTypeId}/availability")
@RequiredArgsConstructor
public class RoomAvailabilityController {

    private final RoomAvailabilityService availabilityService;

    /**
     * Получает информацию о доступности номеров для указанного типа в диапазоне дат.
     * Пример запроса:
     * GET /api/v1/hotels/hotel-1/room-types/rt-deluxe/availability?startDate=2024-12-20&endDate=2024-12-25
     *
     * @param roomTypeId ID типа номера (из пути).
     * @param startDate  Начальная дата в формате YYYY-MM-DD.
     * @param endDate    Конечная дата в формате YYYY-MM-DD.
     * @return Список объектов RoomAvailability, показывающих инвентарь на каждый день.
     */
    @GetMapping
    public ResponseEntity<List<RoomAvailability>> getAvailability(
            @PathVariable String roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<RoomAvailability> availability = availabilityService.getAvailabilityForRange(roomTypeId, startDate, endDate);
        return ResponseEntity.ok(availability);
    }

    /**
     * Быстрая проверка, свободен ли номер в заданном диапазоне дат.
     * Проверяет, есть ли хотя бы один день в диапазоне, когда все номера этого типа забронированы.
     * Пример запроса:
     * GET /api/v1/hotels/hotel-1/room-types/rt-deluxe/availability/check?startDate=2024-12-20&endDate=2024-12-25
     *
     * @param roomTypeId ID типа номера (из пути).
     * @param startDate  Начальная дата.
     * @param endDate    Конечная дата.
     * @return JSON-объект вида {"isAvailable": true/false}
     */
    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkAvailability(
            @PathVariable String roomTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        boolean isFullyBooked = availabilityService.isPeriodFullyBooked(roomTypeId, startDate, endDate);
        // Возвращаем инвертированное значение, так как "доступен ли?" интуитивно понятнее, чем "полностью ли забронирован?"
        Map<String, Boolean> response = Collections.singletonMap("isAvailable", !isFullyBooked);
        return ResponseEntity.ok(response);
    }
}