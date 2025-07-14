package org.hotel.booker.service.impl;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.Hotel;
import org.hotel.booker.model.HotelStatus;
import org.hotel.booker.model.Room;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.HotelRepository;
import org.hotel.booker.repository.RoomRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.HotelService;
import org.hotel.booker.service.RoomAvailabilityService;
import org.hotel.booker.service.exception.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HotelServiceImpl implements HotelService {

    private static final String HOTEL_NOT_FOUND = "Hotel not found with id : ";

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final BookingRepository bookingRepository;
    private final RoomAvailabilityService availabilityService;

    @Override
    @Transactional
    public Hotel createHotel(Hotel hotel) {
        return hotelRepository.save(hotel);
    }

    @Override
    public Hotel getHotelById(String id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(HOTEL_NOT_FOUND + id));
        if (hotel.getStatus() == HotelStatus.DELETED) {
            throw new NotFoundException(HOTEL_NOT_FOUND + id);
        }
        return hotel;
    }

    @Override
    public Page<Hotel> getAllHotels(Pageable pageable) {
        return hotelRepository.findAllByStatus(HotelStatus.ACTIVE, pageable);
    }

    @Override
    public Page<Hotel> searchHotels(String query, Pageable pageable) {
        TextCriteria textCriteria = TextCriteria.forDefaultLanguage().matchingAny(query);
        // Возвращаем только АКТИВНЫЕ отели
        return hotelRepository.findAllByStatusAnd(HotelStatus.ACTIVE, textCriteria, pageable);
    }

    @Override
    @Transactional
    public Hotel updateHotel(String id, Hotel hotelDetails) {
        Hotel hotelToUpdate = getHotelById(id);
        hotelToUpdate.setName(hotelDetails.getName());
        hotelToUpdate.setAddress(hotelDetails.getAddress());
        hotelToUpdate.setDescription(hotelDetails.getDescription());

        return hotelRepository.save(hotelToUpdate);
    }

    @Override
    @Transactional
    public void deleteHotel(String id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(HOTEL_NOT_FOUND + id));

        hotel.setStatus(HotelStatus.DELETED);
        hotelRepository.save(hotel);
    }

    @Override
    public Page<Room> findRoomsByHotelId(String hotelId, Pageable pageable) {
        return roomRepository.findAllByHotelId(hotelId, pageable);
    }

    @Override
    public List<RoomType> findRoomTypesByHotelId(String hotelId) {
        return roomTypeRepository.findAllByHotelId(hotelId);
    }
}