package org.hotel.booker.controller;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.Room;
import org.hotel.booker.service.HotelService;
import org.hotel.booker.service.RoomService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * REST контроллер для управления комнатами (номерами) в отеле.
 * Использует вложенный путь /hotels/{hotelId}/rooms для отражения иерархии.
 */
@RestController
@RequestMapping("/api/v1/hotels/{hotelId}/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomService roomService;
    private final HotelService hotelService; // Нужен для получения списка комнат отеля с пагинацией

    /**
     * Создает новую комнату для указанного отеля.
     *
     * @param hotelId ID отеля, к которому относится комната.
     * @param room    Данные новой комнаты из тела запроса.
     * @return Ответ 201 Created с расположением и телом новой комнаты.
     */
    @PostMapping
    public ResponseEntity<Room> createRoomForHotel(@PathVariable String hotelId, @RequestBody Room room) {
        // Принудительно устанавливаем hotelId из пути для консистентности.
        room.setHotelId(hotelId);
        Room createdRoom = roomService.createRoom(room);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/hotels/{hotelId}/rooms/{roomId}")
                .buildAndExpand(hotelId, createdRoom.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdRoom);
    }

    /**
     * Получает постраничный список всех комнат для указанного отеля.
     *
     * @param hotelId  ID отеля.
     * @param pageable Параметры пагинации (page, size, sort).
     * @return Ответ 200 OK со страницей комнат.
     */
    @GetMapping
    public ResponseEntity<Page<Room>> getRoomsForHotel(@PathVariable String hotelId,
                                                       @PageableDefault(size = 25) Pageable pageable) {
        // Используем метод из HotelService, который был предоставлен в самом первом запросе
        Page<Room> rooms = hotelService.findRoomsByHotelId(hotelId, pageable);
        return ResponseEntity.ok(rooms);
    }

    /**
     * Получает конкретную комнату по её ID.
     *
     * @param hotelId ID отеля (для консистентности пути).
     * @param roomId  ID комнаты.
     * @return Ответ 200 OK с данными комнаты или 404 Not Found.
     */
    @GetMapping("/{roomId}")
    public ResponseEntity<Room> getRoomById(@PathVariable String hotelId, @PathVariable String roomId) {
        // Для строгой проверки можно было бы убедиться, что найденная комната
        // действительно принадлежит отелю с ID = hotelId.
        return roomService.getRoomById(roomId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Обновляет существующую комнату.
     *
     * @param hotelId     ID отеля.
     * @param roomId      ID комнаты для обновления.
     * @param roomDetails Новые данные комнаты из тела запроса.
     * @return Ответ 200 OK с обновленными данными.
     */
    @PutMapping("/{roomId}")
    public ResponseEntity<Room> updateRoom(@PathVariable String hotelId,
                                           @PathVariable String roomId,
                                           @RequestBody Room roomDetails) {
        // Убедимся, что при обновлении не меняется привязка к отелю
        roomDetails.setHotelId(hotelId);
        Room updatedRoom = roomService.updateRoom(roomId, roomDetails);
        return ResponseEntity.ok(updatedRoom);
    }

    /**
     * Удаляет комнату по ID.
     *
     * @param hotelId ID отеля.
     * @param roomId  ID комнаты для удаления.
     * @return Ответ 204 No Content.
     */
    @DeleteMapping("/{roomId}")
    public ResponseEntity<Void> deleteRoom(@PathVariable String hotelId, @PathVariable String roomId) {
        roomService.deleteRoom(roomId);
        return ResponseEntity.noContent().build();
    }
}