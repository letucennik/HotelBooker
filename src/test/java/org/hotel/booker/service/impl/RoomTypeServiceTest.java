package org.hotel.booker.service.impl;

import org.hotel.booker.model.Room;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.RoomRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.RoomAvailabilityService;
import org.hotel.booker.service.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RoomTypeServiceTest {

    @Mock
    private RoomTypeRepository roomTypeRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomAvailabilityService availabilityService;

    @InjectMocks
    private RoomTypeServiceImpl roomTypeService;

    private RoomType testRoomType;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        testRoomType = new RoomType();
        testRoomType.setId("rt1");
        testRoomType.setHotelId("h1");
        testRoomType.setName("Deluxe");
        testRoomType.setBaseCost(new BigDecimal("150.00"));
        testRoomType.setCapacity(2);
    }

    // ─────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────

    @Test
    void createRoomType_ShouldSaveAndInitAvailability() {
        when(roomTypeRepository.save(any(RoomType.class))).thenReturn(testRoomType);

        RoomType result = roomTypeService.createRoomType(testRoomType);

        assertEquals("Deluxe", result.getName());
        verify(roomTypeRepository).save(testRoomType);
        verify(availabilityService).createInitialAvailabilityForRoomType("rt1", "h1", 0);
    }

    // ─────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────

    @Test
    void getRoomTypeById_ShouldReturnOptionalRoomType() {
        when(roomTypeRepository.findById("rt1")).thenReturn(Optional.of(testRoomType));

        Optional<RoomType> result = roomTypeService.getRoomTypeById("rt1");

        assertTrue(result.isPresent());
        assertEquals("rt1", result.get().getId());
    }

    @Test
    void getRoomTypeByHotelAndId_ShouldReturnRoomType_WhenHotelMatches() {
        when(roomTypeRepository.findById("rt1")).thenReturn(Optional.of(testRoomType));

        Optional<RoomType> result = roomTypeService.getRoomTypeByHotelAndId("h1", "rt1");

        assertTrue(result.isPresent());
        assertEquals("Deluxe", result.get().getName());
    }

    @Test
    void getRoomTypeByHotelAndId_ShouldReturnEmpty_WhenHotelNotMatch() {
        when(roomTypeRepository.findById("rt1")).thenReturn(Optional.of(testRoomType));

        Optional<RoomType> result = roomTypeService.getRoomTypeByHotelAndId("h2", "rt1");

        assertTrue(result.isEmpty());
    }

    @Test
    void getAllRoomTypes_ShouldReturnList() {
        when(roomTypeRepository.findAll()).thenReturn(List.of(testRoomType));

        List<RoomType> result = roomTypeService.getAllRoomTypes();

        assertEquals(1, result.size());
        verify(roomTypeRepository).findAll();
    }

    // ─────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────

    @Test
    void updateRoomType_ShouldUpdateFields_WhenHotelMatches() {
        when(roomTypeRepository.findById("rt1")).thenReturn(Optional.of(testRoomType));
        when(roomTypeRepository.save(any(RoomType.class))).thenAnswer(inv -> inv.getArgument(0));

        RoomType details = new RoomType();
        details.setName("Updated");
        details.setBaseCost(new BigDecimal("200.00"));
        details.setCapacity(3);

        RoomType result = roomTypeService.updateRoomType("h1", "rt1", details);

        assertEquals("Updated", result.getName());
        assertEquals(3, result.getCapacity());
        verify(roomTypeRepository).save(testRoomType);
    }

    @Test
    void updateRoomType_ShouldThrow_WhenHotelDoesNotMatch() {
        testRoomType.setHotelId("h1");
        when(roomTypeRepository.findById("rt1")).thenReturn(Optional.of(testRoomType));

        RoomType details = new RoomType();
        details.setName("Fail");

        assertThrows(NotFoundException.class, () ->
                roomTypeService.updateRoomType("h2", "rt1", details));
    }

    @Test
    void updateRoomType_ShouldThrow_WhenRoomTypeNotFound() {
        when(roomTypeRepository.findById("rt404")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                roomTypeService.updateRoomType("h1", "rt404", testRoomType));
    }

    // ─────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────

    @Test
    void deleteRoomType_ShouldRemoveRoomsBookingsAndAvailability() {
        when(roomTypeRepository.findById("rt1")).thenReturn(Optional.of(testRoomType));
        when(roomRepository.findAllByRoomTypeId("rt1")).thenReturn(List.of(
                new Room() {{
                    setId("r1");
                    setRoomTypeId("rt1");
                }}
        ));

        roomTypeService.deleteRoomType("h1", "rt1");

        verify(bookingRepository).deleteAllByRoomIdIn(List.of("r1"));
        verify(roomRepository).deleteAll(anyList());
        verify(availabilityService).deleteAvailabilityForRoomType("rt1");
        verify(roomTypeRepository).delete(testRoomType);
    }

    @Test
    void deleteRoomType_ShouldThrow_WhenRoomTypeNotFound() {
        when(roomTypeRepository.findById("rt404")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                roomTypeService.deleteRoomType("h1", "rt404"));
    }

    @Test
    void deleteRoomType_ShouldThrow_WhenHotelMismatch() {
        testRoomType.setHotelId("h1");
        when(roomTypeRepository.findById("rt1")).thenReturn(Optional.of(testRoomType));

        assertThrows(NotFoundException.class, () ->
                roomTypeService.deleteRoomType("h2", "rt1"));
    }
}
