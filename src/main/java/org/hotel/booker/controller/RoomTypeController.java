package org.hotel.booker.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.service.HotelService;
import org.hotel.booker.service.RoomTypeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/hotels/{hotelId}/room-types")
@RequiredArgsConstructor
public class RoomTypeController {

    private final RoomTypeService roomTypeService;
    private final HotelService hotelService;

    @PostMapping
    public ResponseEntity<RoomType> createRoomTypeForHotel(
            @PathVariable String hotelId,
            @Valid @RequestBody RoomType roomType) {

        // ✅ всегда принудительно выставляем hotelId
        roomType.setHotelId(hotelId);
        RoomType createdRoomType = roomTypeService.createRoomType(roomType);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/hotels/{hotelId}/room-types/{id}")
                .buildAndExpand(hotelId, createdRoomType.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdRoomType);
    }

    @GetMapping
    public ResponseEntity<List<RoomType>> getRoomTypesForHotel(@PathVariable String hotelId) {
        List<RoomType> roomTypes = hotelService.findRoomTypesByHotelId(hotelId);
        return ResponseEntity.ok(roomTypes);
    }

    @GetMapping("/{roomTypeId}")
    public ResponseEntity<RoomType> getRoomTypeById(
            @PathVariable String hotelId,
            @PathVariable String roomTypeId) {

        return roomTypeService.getRoomTypeByHotelAndId(hotelId, roomTypeId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{roomTypeId}")
    public ResponseEntity<RoomType> updateRoomType(
            @PathVariable String hotelId,
            @PathVariable String roomTypeId,
            @Valid @RequestBody RoomType roomTypeDetails) {

        RoomType updatedRoomType = roomTypeService.updateRoomType(hotelId, roomTypeId, roomTypeDetails);
        return ResponseEntity.ok(updatedRoomType);
    }

    @DeleteMapping("/{roomTypeId}")
    public ResponseEntity<Void> deleteRoomType(
            @PathVariable String hotelId,
            @PathVariable String roomTypeId) {

        roomTypeService.deleteRoomType(hotelId, roomTypeId);
        return ResponseEntity.noContent().build();
    }
}
