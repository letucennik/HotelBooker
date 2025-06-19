package org.hotel.booker.repository;

import org.hotel.booker.model.RoomAvailability;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface RoomAvailabilityRepository extends MongoRepository<RoomAvailability, String> {

    List<RoomAvailability> findByRoomTypeIdAndDateBetween(String roomTypeId, LocalDate startDate, LocalDate endDate);

    void deleteAllByRoomTypeId(String roomTypeId);

    @Query(value = "{ 'roomTypeId': ?0, 'date': { '$gte': ?1, '$lt': ?2 }, '$expr': { '$gte': ['$bookedCount', {'$multiply': ['$totalCount', ?3]}] } }", exists = true)
    boolean existsFullyBookedDayInDateRange(String roomTypeId, LocalDate startDate, LocalDate endDate, double overbookingFactor);
}
