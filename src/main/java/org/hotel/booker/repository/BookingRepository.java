package org.hotel.booker.repository;

import org.hotel.booker.model.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends MongoRepository<Booking, String> {

    List<Booking> findAllByRoomId(String roomId);

    Page<Booking> findAllByUserId(String userId, Pageable pageable);

    void deleteAllByRoomIdIn(List<String> roomIds);

    Optional<Booking> findByIdempotencyKey(String idempotencyKey);

    @Query("{" +
            "  '_id': :#{#booking.id}," +
            "  'idempotencyKey': { '$eq': :#{#booking.idempotencyKey} }" +
            "}")
    Booking insertIfKeyExists(Booking booking);
}
