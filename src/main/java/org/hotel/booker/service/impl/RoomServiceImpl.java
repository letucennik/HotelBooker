package org.hotel.booker.service.impl;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.Room;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.RoomRepository;
import org.hotel.booker.service.RoomAvailabilityService;
import org.hotel.booker.service.RoomService;
import org.hotel.booker.service.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomServiceImpl implements RoomService {

    private static final String ROOM_NOT_FOUND = "Room not found";

    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    private final RoomAvailabilityService availabilityService;

    @Override
    @Transactional
    public Room createRoom(Room room) {
        availabilityService.changeTotalCountForRoomType(room.getRoomTypeId(), 1);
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
        Room roomToUpdate = roomRepository.findById(id).orElseThrow(() -> new NotFoundException(ROOM_NOT_FOUND));
        String oldRoomTypeId = roomToUpdate.getRoomTypeId();
        String newRoomTypeId = roomDetails.getRoomTypeId();

        if (!oldRoomTypeId.equals(newRoomTypeId)) {
            availabilityService.changeTotalCountForRoomType(oldRoomTypeId, -1);
            availabilityService.changeTotalCountForRoomType(newRoomTypeId, 1);
        }

        roomToUpdate.setName(roomDetails.getName());
        roomToUpdate.setHotelId(roomDetails.getHotelId());
        roomToUpdate.setDescription(roomDetails.getDescription());
        roomToUpdate.setRoomTypeId(newRoomTypeId);
        roomToUpdate.setRoomStatus(roomDetails.getRoomStatus());
        roomToUpdate.setImageURL(roomDetails.getImageURL());

        return roomRepository.save(roomToUpdate);
    }

    @Override
    @Transactional
    public void deleteRoom(String id) {
        Room roomToDelete = roomRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ROOM_NOT_FOUND));
        bookingRepository.deleteAllByRoomIdIn(List.of(id));
        availabilityService.changeTotalCountForRoomType(roomToDelete.getRoomTypeId(), -1);
        roomRepository.delete(roomToDelete);
    }
}