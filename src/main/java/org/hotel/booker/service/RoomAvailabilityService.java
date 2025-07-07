package org.hotel.booker.service;

import org.hotel.booker.model.RoomAvailability;

import java.time.LocalDate;
import java.util.List;

public interface RoomAvailabilityService {

    void createInitialAvailabilityForRoomType(String roomTypeId, String hotelId, int totalCount);

    void deleteAvailabilityForRoomType(String roomTypeId);

    void deleteAvailabilityForHotel(String hotelId);

    void changeTotalCountForRoomType(String roomTypeId, int delta);

    void ensureAvailabilityExistsForFuture();

    List<RoomAvailability> getAvailabilityForRange(String roomTypeId, LocalDate startDate, LocalDate endDate);
    
    boolean isPeriodFullyBooked(String roomTypeId, LocalDate startDate, LocalDate endDate);
}
