package org.hotel.booker.repository;

import org.hotel.booker.model.Hotel;
import org.hotel.booker.model.HotelStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface HotelRepository extends MongoRepository<Hotel, String> {

    Page<Hotel> findAllByStatusAnd(HotelStatus status, TextCriteria criteria, Pageable pageable);

    // И добавить фильтр в обычный поиск
    Page<Hotel> findAllByStatus(HotelStatus status, Pageable pageable);
}
