package org.hotel.booker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hotel.booker.model.*;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.HotelRepository;
import org.hotel.booker.repository.UserRepository;
import org.hotel.booker.service.BookingService;
import org.hotel.booker.service.RoomService;
import org.hotel.booker.service.RoomTypeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@Profile("dev") // Этот компонент будет активен только при профиле 'dev'
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final HotelRepository hotelRepository;
    private final RoomTypeService roomTypeService;
    private final RoomService roomService;
    private final BookingService bookingService;
    private final BookingRepository bookingRepository;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("admin123")); // дефолтный пароль
            admin.setRoles(List.of("ADMIN"));
            userRepository.save(admin);
            log.info("Создан админ-пользователь: admin / admin123");
        }

        if (hotelRepository.count() > 0) {
            log.info("Данные уже существуют. Инициализация пропущена.");
            return;
        }

        log.info("База данных пуста. Начинаю инициализацию тестовых данных...");

        // --- Отель 1: "Grand Hyatt" ---
        Hotel hotel1 = new Hotel();
        hotel1.setName("Grand Hyatt");
        hotel1.setAddress("123 Luxury Ave, New York, NY");
        hotel1.setDescription("A premium hotel in the heart of the city.");
        hotel1.setStatus(HotelStatus.ACTIVE);
        hotelRepository.save(hotel1);
        log.info("Создан отель: {}", hotel1.getName());

        // --- Типы номеров для Grand Hyatt ---
        RoomType standardType = createRoomType(hotel1, "Standard Room", new BigDecimal("150.00"), 2);
        RoomType deluxeType = createRoomType(hotel1, "Deluxe Room", new BigDecimal("250.00"), 2);
        RoomType suiteType = createRoomType(hotel1, "Executive Suite", new BigDecimal("450.00"), 4);

        // --- Комнаты для Grand Hyatt ---
        for (int i = 1; i <= 5; i++) createRoom(hotel1, standardType, "Standard " + (100 + i), RoomStatus.AVAILABLE);
        for (int i = 1; i <= 3; i++) createRoom(hotel1, deluxeType, "Deluxe " + (200 + i), RoomStatus.AVAILABLE);
        createRoom(hotel1, suiteType, "The Presidential Suite", RoomStatus.OUT_OF_SERVICE);


        // --- Отель 2: "Cozy Inn" ---
        Hotel hotel2 = new Hotel();
        hotel2.setName("Cozy Inn");
        hotel2.setAddress("45 Comfort St, San Francisco, CA");
        hotel2.setDescription("A charming and affordable inn.");
        hotel2.setStatus(HotelStatus.ACTIVE);
        hotelRepository.save(hotel2);
        log.info("Создан отель: {}", hotel2.getName());

        // --- Типы номеров и комнаты для Cozy Inn ---
        RoomType singleType = createRoomType(hotel2, "Single Room", new BigDecimal("80.00"), 1);
        for (int i = 1; i <= 10; i++) createRoom(hotel2, singleType, "Room " + i, RoomStatus.AVAILABLE);


        // --- Создаем тестовое бронирование ---
        LocalDate today = LocalDate.now();
        bookingService.createBooking("user-123-mock", standardType.getId(), today.plusDays(10), today.plusDays(12), "123");
        log.info("Создано тестовое бронирование для user-123-mock");

        // --- Создаем бронирование для другого юзера, чтобы проверить разграничение прав ---
        Booking otherBooking = new Booking();
        otherBooking.setUserId("another-user-id");
        otherBooking.setHotelId(hotel2.getId());
        otherBooking.setRoomTypeId(singleType.getId());
        otherBooking.setCheckInDate(today.plusDays(5));
        otherBooking.setCheckOutDate(today.plusDays(6));
        otherBooking.setStatus(BookingStatus.CONFIRMED);
        otherBooking.setFinalCost(new BigDecimal("80.00"));
        bookingRepository.save(otherBooking);
        log.info("Создано тестовое бронирование для another-user-id");

        log.info("Инициализация данных завершена.");
    }

    // Вспомогательные методы для чистоты кода
    private RoomType createRoomType(Hotel hotel, String name, BigDecimal cost, int capacity) {
        RoomType type = new RoomType();
        type.setHotelId(hotel.getId());
        type.setName(name);
        type.setBaseCost(cost);
        type.setCapacity(capacity);
        RoomType savedType = roomTypeService.createRoomType(type);
        log.info("  -> Создан тип номера: {}", name);
        return savedType;
    }

    private void createRoom(Hotel hotel, RoomType type, String name, RoomStatus status) {
        Room room = new Room();
        room.setHotelId(hotel.getId());
        room.setRoomTypeId(type.getId());
        room.setName(name);
        room.setRoomStatus(status);
        roomService.createRoom(room);
        log.info("    -> Создана комната: {}", name);
    }
}