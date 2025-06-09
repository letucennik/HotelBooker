package org.hotel.booker.repository;

import org.hotel.booker.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends MongoRepository<Booking, String> {

    List<Booking> findAllByRoomId(String roomId);

    Page<Booking> findAllByUserId(String userId, Pageable pageable);

    @Query("{'roomId' : {'$in' : ?0 }, 'status': 'CONFIRMED', 'checkOutDate' : { '$gt' : ?1 }, 'checkInDate' : {'$lt' : ?2}}")
    List<Booking> findConflictingBookings(List<String> roomIds, LocalDate checkInDate, LocalDate checkOutDate);

    void deleteAllByRoomIdIn(List<String> roomIds);
}
