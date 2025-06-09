package org.hotel.booker.service;

import org.hotel.booker.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomService {

    Room createRoom(Room room);

    Optional<Room> getRoomById(String id);

    List<Room> getAllRooms();

    Room updateRoom(String id, Room room);

    void deleteRoom(String id);
}