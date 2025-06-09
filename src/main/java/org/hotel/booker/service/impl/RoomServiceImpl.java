package org.hotel.booker.service.impl;

import org.hotel.booker.model.Room;
import org.hotel.booker.repository.RoomRepository;
import org.hotel.booker.service.RoomService;
import org.hotel.booker.service.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private static final String ROOM_NOT_FOUND = "Room not found";

    private final RoomRepository roomRepository;

    public RoomServiceImpl(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    @Transactional
    public Room createRoom(Room room) {
        return roomRepository.save(room);
    }

    @Override
    public Optional<Room> getRoomById(String id) {
        return roomRepository.findById(id);
    }

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    @Transactional
    public Room updateRoom(String id, Room roomDetails) {
        return roomRepository.findById(id)
                .map(room -> {
                    room.setName(roomDetails.getName());
                    room.setHotel(roomDetails.getHotel());
                    room.setDescription(roomDetails.getDescription());
                    room.setRoomType(roomDetails.getRoomType());
                    room.setRoomStatus(roomDetails.getRoomStatus());
                    room.setImageURL(roomDetails.getImageURL());
                    return roomRepository.save(room);
                })
                .orElseThrow(() -> new NotFoundException(ROOM_NOT_FOUND));
    }

    @Override
    @Transactional
    public void deleteRoom(String id) {
        roomRepository.findById(id)
                .ifPresentOrElse(
                        roomRepository::delete,
                        () -> {
                            throw new NotFoundException(ROOM_NOT_FOUND);
                        }
                );
    }
}