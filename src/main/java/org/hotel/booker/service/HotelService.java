package org.hotel.booker.service;

import org.hotel.booker.model.Hotel;
import org.hotel.booker.model.Room;
import org.hotel.booker.model.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface HotelService {

    Hotel createHotel(Hotel hotel);

    Hotel getHotelById(String id);

    Page<Hotel> getAllHotels(Pageable pageable);

    Page<Hotel> searchHotels(String query, Pageable pageable);

    Hotel updateHotel(String id, Hotel hotelDetails);

    void deleteHotel(String id);

    Page<Room> findRoomsByHotelId(String hotelId, Pageable pageable);

    List<RoomType> findRoomTypesByHotelId(String hotelId);
}
