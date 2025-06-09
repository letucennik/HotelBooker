package org.hotel.booker.service;

public interface RoomAvailabilityService {

    void createInitialAvailabilityForRoomType(String roomTypeId, String hotelId, int totalCount);

    void deleteAvailabilityForRoomType(String roomTypeId);

    void deleteAvailabilityForHotel(String hotelId);

    void changeTotalCountForRoomType(String roomTypeId, int totalCount);

    void ensureAvailabilityExistsForFuture();
}
