package org.hotel.booker.controller;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.service.HotelService;
import org.hotel.booker.service.RoomTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.validation.Valid;
import java.net.URI;
import java.util.List;

/**
 * REST контроллер для управления типами номеров.
 * Использует вложенный путь /hotels/{hotelId}/room-types,
 * чтобы отразить иерархическую связь между отелем и типом номера.
 */
@RestController
@RequestMapping("/api/v1/hotels/{hotelId}/room-types")
@RequiredArgsConstructor
public class RoomTypeController {

    private final RoomTypeService roomTypeService;
    private final HotelService hotelService; // Нужен для получения списка типов для отеля

    /**
     * Создает новый тип номера для указанного отеля.
     *
     * @param hotelId  ID отеля, к которому относится тип номера (из пути).
     * @param roomType Данные нового типа номера из тела запроса.
     * @return Ответ 201 Created с расположением и телом нового типа номера.
     */
    @PostMapping
    public ResponseEntity<RoomType> createRoomTypeForHotel(@PathVariable String hotelId, @Valid @RequestBody RoomType roomType) {
        // Устанавливаем hotelId из пути, чтобы обеспечить консистентность данных.
        // Это защищает от ситуации, когда в пути один hotelId, а в теле запроса - другой.
        roomType.setHotelId(hotelId);
        RoomType createdRoomType = roomTypeService.createRoomType(roomType);

        // Формируем URI для созданного ресурса
        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath() // Начинаем с базового пути приложения
                .path("/api/v1/hotels/{hotelId}/room-types/{id}")
                .buildAndExpand(hotelId, createdRoomType.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdRoomType);
    }

    /**
     * Получает список всех типов номеров для указанного отеля.
     *
     * @param hotelId ID отеля.
     * @return Ответ 200 OK со списком типов номеров.
     */
    @GetMapping
    public ResponseEntity<List<RoomType>> getRoomTypesForHotel(@PathVariable String hotelId) {
        // Используем метод из HotelService, который был предоставлен в самом начале
        List<RoomType> roomTypes = hotelService.findRoomTypesByHotelId(hotelId);
        return ResponseEntity.ok(roomTypes);
    }

    /**
     * Получает конкретный тип номера по его ID.
     *
     * @param hotelId    ID отеля (используется для консистентности пути).
     * @param roomTypeId ID типа номера.
     * @return Ответ 200 OK с данными или 404 Not Found.
     */
    @GetMapping("/{roomTypeId}")
    public ResponseEntity<RoomType> getRoomTypeById(@PathVariable String hotelId, @PathVariable String roomTypeId) {
        // В более сложной системе здесь стоило бы проверить,
        // что roomTypeId действительно принадлежит hotelId.
        // Сейчас просто используем прямой поиск по ID типа номера.
        return roomTypeService.getRoomTypeById(roomTypeId)
                .map(ResponseEntity::ok) // Если Optional не пуст, оборачиваем в ResponseEntity.ok()
                .orElse(ResponseEntity.notFound().build()); // Если пуст, возвращаем 404
    }

    /**
     * Обновляет существующий тип номера.
     *
     * @param hotelId         ID отеля.
     * @param roomTypeId      ID типа номера для обновления.
     * @param roomTypeDetails Новые данные из тела запроса.
     * @return Ответ 200 OK с обновленными данными.
     */
    @PutMapping("/{roomTypeId}")
    public ResponseEntity<RoomType> updateRoomType(@PathVariable String hotelId,
                                                   @PathVariable String roomTypeId,
                                                   @Valid @RequestBody RoomType roomTypeDetails) {
        // Убедимся, что при обновлении не меняется привязка к отелю
        roomTypeDetails.setHotelId(hotelId);
        RoomType updatedRoomType = roomTypeService.updateRoomType(roomTypeId, roomTypeDetails);
        return ResponseEntity.ok(updatedRoomType);
    }

    /**
     * Удаляет тип номера по ID.
     *
     * @param hotelId    ID отеля.
     * @param roomTypeId ID типа номера для удаления.
     * @return Ответ 204 No Content.
     */
    @DeleteMapping("/{roomTypeId}")
    public ResponseEntity<Void> deleteRoomType(@PathVariable String hotelId, @PathVariable String roomTypeId) {
        roomTypeService.deleteRoomType(roomTypeId);
        return ResponseEntity.noContent().build();
    }
}