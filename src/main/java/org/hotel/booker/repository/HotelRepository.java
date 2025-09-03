package org.hotel.booker.repository;

import org.hotel.booker.model.Hotel;
import org.hotel.booker.model.HotelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

public interface HotelRepository extends MongoRepository<Hotel, String> {

    @Query("{ 'status' : ?0, '$text': { '$search': ?1 } }")
    Page<Hotel> findAllByStatusAndTextSearch(HotelStatus status, String searchQuery, Pageable pageable);

    // И добавить фильтр в обычный поиск
    Page<Hotel> findAllByStatus(HotelStatus status, Pageable pageable);
}
