package org.hotel.booker.service.impl;

import com.mongodb.client.result.UpdateResult;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.hotel.booker.model.Booking;
import org.hotel.booker.model.BookingStatus;
import org.hotel.booker.model.RoomAvailability;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.RoomAvailabilityRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.BookingService;
import org.hotel.booker.service.exception.BookingFailedException;
import org.hotel.booker.service.exception.NotFoundException;
import org.hotel.booker.service.exception.PermissionDeniedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final MongoTemplate mongoTemplate;
    private final BookingRepository bookingRepository;
    private final RoomAvailabilityRepository availabilityRepository;
    private final RoomTypeRepository roomTypeRepository;

    private static final double OVERBOOKING_FACTOR = 1.1;

    @Override
    @Transactional
    public Booking createBooking(String userId, String roomTypeId, LocalDate checkInDate, LocalDate checkOutDate) {
        long daysToBook = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (daysToBook <= 0) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }
        boolean success = tryToBookAvailableSlots(roomTypeId, checkInDate, checkOutDate, daysToBook);
        if (success) {
            RoomType roomType = roomTypeRepository.findById(roomTypeId).orElseThrow(() -> new NotFoundException("RoomType not found: " + roomTypeId));
            Booking booking = new Booking();
            booking.setUserId(userId);
            booking.setHotelId(roomType.getHotelId());
            booking.setRoomTypeId(roomTypeId);
            booking.setCheckInDate(checkInDate);
            booking.setCheckOutDate(checkOutDate);
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setFinalCost(roomType.getBaseCost().multiply(java.math.BigDecimal.valueOf(daysToBook)));
            return bookingRepository.save(booking);
        } else {
            throw new BookingFailedException("Failed to book room. It might have been booked by someone else.");
        }
    }

    private boolean tryToBookAvailableSlots(String roomTypeId, LocalDate checkInDate, LocalDate checkOutDate, long daysToBook) {
        Query query = Query.query(Criteria.where("roomTypeId").is(roomTypeId).and("date").gte(checkInDate).lt(checkOutDate).and("$expr").is(new Document("$lt", List.of("$bookedCount", new Document("$multiply", List.of("$totalCount", OVERBOOKING_FACTOR))))));
        Update update = new Update().inc("bookedCount", 1);
        UpdateResult result = mongoTemplate.updateMulti(query, update, RoomAvailability.class);

        if (result.getModifiedCount() == daysToBook) {
            return true;
        } else {
            if (result.getModifiedCount() > 0) {
                Query rollbackQuery = new Query(Criteria.where("roomTypeId").is(roomTypeId).and("date").gte(checkInDate).lt(checkOutDate));
                Update rollbackUpdate = new Update().inc("bookedCount", -1);
                mongoTemplate.updateMulti(rollbackQuery, rollbackUpdate, RoomAvailability.class);
            }
            return false;
        }
    }

    @Override
    @Transactional
    public void cancelBooking(String bookingId, String userId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));

        if (!booking.getUserId().equals(userId)) {
            throw new PermissionDeniedException("User does not have permission to cancel this booking.");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            return;
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        Query query = new Query(Criteria.where("roomTypeId").is(booking.getRoomTypeId()).and("date").gte(booking.getCheckInDate()).lt(booking.getCheckOutDate()));
        Update update = new Update().inc("bookedCount", -1);
        mongoTemplate.updateMulti(query, update, RoomAvailability.class);
    }

    @Override
    public Booking getBookingById(String id) {
        return bookingRepository.findById(id).orElseThrow(() -> new NotFoundException("Booking not found: " + id));
    }

    @Override
    public Page<Booking> findBookingsByUser(String userId, Pageable page) {
        return bookingRepository.findAllByUserId(userId, page);
    }

    @Override
    public boolean isRoomTypeAvailable(String roomTypeId, LocalDate startDate, LocalDate endDate) {
        List<RoomAvailability> availabilityList = availabilityRepository.findByRoomTypeIdAndDateBetween(roomTypeId, startDate, endDate.minusDays(1));
        long daysInRange = ChronoUnit.DAYS.between(startDate, endDate);
        if (availabilityList.size() != daysInRange) return false;
        return availabilityList.stream().allMatch(ra -> ra.getBookedCount() < ra.getTotalCount() * OVERBOOKING_FACTOR);
    }
}
