package org.hotel.booker.repository;

import org.hotel.booker.model.RoomType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RoomTypeRepository extends MongoRepository<RoomType, String> {

    List<RoomType> findAllByHotelId(String hotelId);

    void deleteAllByHotelId(String hotelId);
}
