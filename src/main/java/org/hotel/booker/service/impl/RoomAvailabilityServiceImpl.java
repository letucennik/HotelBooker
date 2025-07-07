package org.hotel.booker.service.impl;

import lombok.RequiredArgsConstructor;
import org.hotel.booker.model.RoomAvailability;
import org.hotel.booker.repository.RoomAvailabilityRepository;
import org.hotel.booker.service.RoomAvailabilityService;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomAvailabilityServiceImpl implements RoomAvailabilityService {

    private final MongoTemplate mongoTemplate;
    private final RoomAvailabilityRepository roomAvailabilityRepository;

    private static final int AVAILABILITY_HORIZON_DAYS = 730;

    @Override
    public void createInitialAvailabilityForRoomType(String roomTypeId, String hotelId, int totalCount) {
        LocalDate today = LocalDate.now();
        List<RoomAvailability> availabilityList = new ArrayList<>();
        for (int i = 0; i < AVAILABILITY_HORIZON_DAYS; i++) {
            RoomAvailability availability = new RoomAvailability();
            availability.setRoomTypeId(roomTypeId);
            availability.setHotelId(hotelId);
            availability.setDate(today.plusDays(i));
            availability.setTotalCount(totalCount);
            availability.setBookedCount(0);
            availabilityList.add(availability);
        }
        mongoTemplate.insertAll(availabilityList);
    }

    @Override
    public void deleteAvailabilityForRoomType(String roomTypeId) {
        roomAvailabilityRepository.deleteAllByRoomTypeId(roomTypeId);
    }

    @Override
    public void deleteAvailabilityForHotel(String hotelId) {
        Query query = new Query(Criteria.where("hotelId").is(hotelId));
        mongoTemplate.remove(query, RoomAvailability.class);
    }

    @Override
    public void changeTotalCountForRoomType(String roomTypeId, int delta) {
        if (delta == 0) return;

        Query query = new Query(Criteria.where("roomTypeId").is(roomTypeId));
        Update update = new Update().inc("totalCount", delta);
        mongoTemplate.updateMulti(query, update, RoomAvailability.class);
    }

    @Override
    @Scheduled(cron = "0 0 1 * * ?")
    public void ensureAvailabilityExistsForFuture() {
        System.out.println("Running scheduled job to ensure future availability...");
    }

    @Override
    public List<RoomAvailability> getAvailabilityForRange(String roomTypeId, LocalDate startDate, LocalDate endDate) {
        // Просто делегируем вызов репозиторию
        return roomAvailabilityRepository.findByRoomTypeIdAndDateBetween(roomTypeId, startDate, endDate);
    }

    @Override
    public boolean isPeriodFullyBooked(String roomTypeId, LocalDate startDate, LocalDate endDate) {
        // Делегируем вызов репозиторию. Фактор овербукинга здесь не нужен,
        // поэтому ставим 1.0 (т.е. 100% загрузка).
        // Метод в репозитории ищет дни, где bookedCount >= totalCount.
        return roomAvailabilityRepository.existsFullyBookedDayInDateRange(roomTypeId, startDate, endDate, 1.0);
    }
}
