package org.hotel.booker.service.impl;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.Room;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.RoomRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.RoomAvailabilityService;
import org.hotel.booker.service.RoomTypeService;
import org.hotel.booker.service.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomTypeServiceImpl implements RoomTypeService {

    private static final String ROOM_TYPE_NOT_FOUND = "Room type not found";

    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final RoomAvailabilityService availabilityService;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public RoomType createRoomType(RoomType roomType) {
        RoomType savedRoomType = roomTypeRepository.save(roomType);
        availabilityService.createInitialAvailabilityForRoomType(savedRoomType.getId(), savedRoomType.getHotelId(), 0);
        return savedRoomType;
    }

    @Override
    public Optional<RoomType> getRoomTypeById(String id) {
        return roomTypeRepository.findById(id);
    }

    @Override
    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAll();
    }

    @Override
    @Transactional
    public RoomType updateRoomType(String id, RoomType roomTypeDetails) {
        return roomTypeRepository.findById(id)
                .map(roomType -> {
                    roomType.setName(roomTypeDetails.getName());
                    roomType.setBaseCost(roomTypeDetails.getBaseCost());
                    roomType.setCapacity(roomTypeDetails.getCapacity());
                    return roomTypeRepository.save(roomType);
                })
                .orElseThrow(() -> new NotFoundException(ROOM_TYPE_NOT_FOUND));
    }

    @Override
    @Transactional
    public void deleteRoomType(String id) {
        RoomType roomType = roomTypeRepository.findById(id).orElseThrow(() -> new NotFoundException(ROOM_TYPE_NOT_FOUND));
        List<Room> roomsToDelete = roomRepository.findAllByRoomTypeId(roomType.getId());
        if (!roomsToDelete.isEmpty()) {
            List<String> roomIdsToDelete = roomsToDelete.stream().map(Room::getId).toList();
            bookingRepository.deleteAllByRoomIdIn(roomIdsToDelete);
            roomRepository.deleteAll(roomsToDelete);
        }
        availabilityService.deleteAvailabilityForRoomType(roomType.getId());
        roomTypeRepository.delete(roomType);
    }
}