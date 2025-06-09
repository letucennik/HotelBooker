package org.hotel.booker.service.impl;

import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.RoomTypeService;
import org.hotel.booker.service.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class RoomTypeServiceImpl implements RoomTypeService {

    private static final String ROOM_TYPE_NOT_FOUND = "Room type not found";

    private final RoomTypeRepository roomTypeRepository;

    public RoomTypeServiceImpl(RoomTypeRepository roomTypeRepository) {
        this.roomTypeRepository = roomTypeRepository;
    }

    @Override
    @Transactional
    public RoomType createRoomType(RoomType roomType) {
        return roomTypeRepository.save(roomType);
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
                    roomType.setHotel(roomTypeDetails.getHotel());
                    roomType.setBaseCost(roomTypeDetails.getBaseCost());
                    return roomTypeRepository.save(roomType);
                })
                .orElseThrow(() -> new NotFoundException(ROOM_TYPE_NOT_FOUND));
    }

    @Override
    @Transactional
    public void deleteRoomType(String id) {
        roomTypeRepository.findById(id)
                .ifPresentOrElse(
                        roomTypeRepository::delete,
                        () -> {
                            throw new NotFoundException(ROOM_TYPE_NOT_FOUND);
                        }
                );
    }
}