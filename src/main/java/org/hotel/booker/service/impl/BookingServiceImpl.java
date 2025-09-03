package org.hotel.booker.service.impl;

import com.mongodb.DuplicateKeyException;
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
import org.hotel.booker.service.exception.InvalidStatusException;
import org.hotel.booker.service.exception.NotFoundException;
import org.hotel.booker.service.exception.PermissionDeniedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.BasicQuery;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Optional;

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
    public Booking createBooking(String userId, String roomTypeId, LocalDate checkInDate, LocalDate checkOutDate, String idempotencyKey) {
        // 1. СНАЧАЛА пытаемся найти существующую бронь по ключу
        Optional<Booking> existingBooking = bookingRepository.findByIdempotencyKey(idempotencyKey);
        if (existingBooking.isPresent()) {
            return existingBooking.get();
        }
        long daysToBook = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (daysToBook <= 0) {
            throw new IllegalArgumentException("Check-out date must be after check-in date.");
        }

        RoomType roomType = roomTypeRepository.findById(roomTypeId)
                .orElseThrow(() -> new NotFoundException("RoomType not found: " + roomTypeId));

        Booking booking = new Booking();
        booking.setIdempotencyKey(idempotencyKey);
        booking.setUserId(userId);
        booking.setHotelId(roomType.getHotelId());
        booking.setRoomTypeId(roomTypeId);
        booking.setCheckInDate(checkInDate);
        booking.setCheckOutDate(checkOutDate);
        booking.setStatus(BookingStatus.PENDING_PAYMENT);
        booking.setFinalCost(roomType.getBaseCost().multiply(java.math.BigDecimal.valueOf(daysToBook)));

        try {
            // Монго автоматически сгенерирует _id при вставке
            return mongoTemplate.insert(booking);
        } catch (DuplicateKeyException e) {
            // Если вставка не удалась из-за дубликата ключа (idempotencyKey),
            // значит, другой поток уже успел сохранить бронь с этим ключом.
            // Ищем бронь, которая уже должна быть сохранена другим потоком
            return bookingRepository.findByIdempotencyKey(idempotencyKey)
                    .orElseThrow(() -> new BookingFailedException("Booking process failed due to concurrent request. Please try again."));
        }
    }

    @Override
    @Transactional
    public Booking confirmBooking(String bookingId) {
        // 1. Находим бронь
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));

        // 2. Проверяем статус
        if (booking.getStatus() != BookingStatus.PENDING_PAYMENT) {
            throw new InvalidStatusException("Booking must be in PENDING_PAYMENT status for confirmation. Current status: " + booking.getStatus());
        }

        // 3. Извлекаем все необходимые данные ИЗ БРОНИ
        String roomTypeId = booking.getRoomTypeId();
        LocalDate checkInDate = booking.getCheckInDate();
        LocalDate checkOutDate = booking.getCheckOutDate();

        // 4. Рассчитываем daysToBook на основе дат из брони
        long daysToBook = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (daysToBook <= 0) {
            throw new IllegalStateException("Invalid booking dates in booking: " + bookingId);
        }

        // 5. Проверяем доступность и атомарно обновляем RoomAvailability
        // (Весь твой код с atomicFilter, updateMulti и проверкой updateResult)
        Document atomicFilter = buildAtomicAvailabilityFilter(roomTypeId, checkInDate, checkOutDate);
        Query atomicQuery = new BasicQuery(atomicFilter);
        Update updateOperation = new Update().inc("bookedCount", 1);
        UpdateResult updateResult = mongoTemplate.updateMulti(atomicQuery, updateOperation, RoomAvailability.class);

        if (updateResult.getModifiedCount() < daysToBook) {
            // Rollback логика...
            throw new BookingFailedException("Failed to confirm booking. Not enough availability.");
        }

        // 6. Если все ок, обновляем статус брони и сохраняем
        booking.setStatus(BookingStatus.CONFIRMED);
        return bookingRepository.save(booking); // <-- ВОЗВРАЩАЕМ РЕЗУЛЬТАТ
    }

    private Document buildAtomicAvailabilityFilter(String roomTypeId, LocalDate checkIn, LocalDate checkOut) {
        Document filter = new Document("roomTypeId", roomTypeId);
        filter.append("date", new Document("$gte", checkIn).append("$lt", checkOut));
        filter.append("$expr",
                new Document("$gte", Arrays.asList(
                        new Document("$multiply", Arrays.asList("$totalCount", OVERBOOKING_FACTOR)),
                        new Document("$add", Arrays.asList("$bookedCount", 1))
                ))
        );
        return filter;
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
        long daysInRange = ChronoUnit.DAYS.between(startDate, endDate);
        if (daysInRange <= 0) return false;
        return !availabilityRepository.existsFullyBookedDayInDateRange(roomTypeId, startDate, endDate, OVERBOOKING_FACTOR);
    }
}
