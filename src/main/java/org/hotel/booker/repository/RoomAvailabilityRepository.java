package org.hotel.booker.repository;

import org.hotel.booker.model.RoomAvailability;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface RoomAvailabilityRepository extends MongoRepository<RoomAvailability, String> {

    List<RoomAvailability> findByRoomTypeIdAndDateBetween(String roomTypeId, LocalDate startDate, LocalDate endDate);

    void deleteAllByRoomTypeId(String roomTypeId);
}
