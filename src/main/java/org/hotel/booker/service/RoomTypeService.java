package org.hotel.booker.service;

import org.hotel.booker.model.RoomType;

import java.util.List;
import java.util.Optional;

public interface RoomTypeService {

    RoomType createRoomType(RoomType roomType);

    Optional<RoomType> getRoomTypeById(String id);

    List<RoomType> getAllRoomTypes();

    RoomType updateRoomType(String id, RoomType roomType);

    void deleteRoomType(String id);
}
