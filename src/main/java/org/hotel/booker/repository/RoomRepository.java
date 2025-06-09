package org.hotel.booker.repository;

import org.hotel.booker.model.Room;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RoomRepository extends MongoRepository<Room, String> {

    List<Room> findAllByHotelId(String hotel);

    Page<Room> findAllByHotelId(String hotelId, Pageable pageable);

    List<Room> findAllByRoomTypeId(String roomTypeId);

    List<Room> findAllByHotelIdAndRoomTypeId(String hotelId, String roomTypeId);
}
