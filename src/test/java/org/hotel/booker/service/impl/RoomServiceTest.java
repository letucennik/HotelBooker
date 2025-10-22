package org.hotel.booker.service.impl;

import org.hotel.booker.model.Room;
import org.hotel.booker.model.RoomStatus;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.RoomRepository;
import org.hotel.booker.service.RoomAvailabilityService;
import org.hotel.booker.service.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomAvailabilityService availabilityService;

    @InjectMocks
    private RoomServiceImpl roomService;

    private Room testRoom;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        testRoom = new Room();
        testRoom.setId("r1");
        testRoom.setHotelId("h1");
        testRoom.setRoomTypeId("rt1");
        testRoom.setName("Room 101");
        testRoom.setDescription("Cozy room");
        testRoom.setRoomStatus(RoomStatus.AVAILABLE);
        testRoom.setImageURL("image.jpg");
    }

    // ─────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────

    @Test
    void createRoom_ShouldIncreaseAvailabilityAndSaveRoom() {
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));

        Room result = roomService.createRoom(testRoom);

        assertEquals("Room 101", result.getName());
        verify(availabilityService).changeTotalCountForRoomType("rt1", 1);
        verify(roomRepository).save(testRoom);
    }

    // ─────────────────────────────────────────────
    // READ
    // ─────────────────────────────────────────────

    @Test
    void getRoomById_ShouldReturnRoom_WhenExists() {
        when(roomRepository.findById("r1")).thenReturn(Optional.of(testRoom));

        Optional<Room> result = roomService.getRoomById("r1");

        assertTrue(result.isPresent());
        assertEquals("Room 101", result.get().getName());
    }

    @Test
    void getAllRooms_ShouldReturnListOfRooms() {
        when(roomRepository.findAll()).thenReturn(List.of(testRoom));

        List<Room> result = roomService.getAllRooms();

        assertEquals(1, result.size());
        assertEquals("Room 101", result.get(0).getName());
    }

    // ─────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────

    @Test
    void updateRoom_ShouldUpdateFields_WhenRoomExistsAndSameRoomType() {
        when(roomRepository.findById("r1")).thenReturn(Optional.of(testRoom));
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));

        Room updated = new Room();
        updated.setRoomTypeId("rt1"); // тот же тип
        updated.setName("Updated Room");
        updated.setDescription("New desc");
        updated.setHotelId("h2");
        updated.setRoomStatus(RoomStatus.OUT_OF_SERVICE);
        updated.setImageURL("new.jpg");

        Room result = roomService.updateRoom("r1", updated);

        assertEquals("Updated Room", result.getName());
        assertEquals("h2", result.getHotelId());
        assertEquals(RoomStatus.OUT_OF_SERVICE, result.getRoomStatus());
        verify(availabilityService, never()).changeTotalCountForRoomType(anyString(), anyInt());
        verify(roomRepository).save(any(Room.class));
    }

    @Test
    void updateRoom_ShouldAdjustAvailability_WhenRoomTypeChanged() {
        when(roomRepository.findById("r1")).thenReturn(Optional.of(testRoom));
        when(roomRepository.save(any(Room.class))).thenAnswer(inv -> inv.getArgument(0));

        Room updated = new Room();
        updated.setRoomTypeId("rt2"); // другой тип
        updated.setName("Updated Room");

        roomService.updateRoom("r1", updated);

        verify(availabilityService).changeTotalCountForRoomType("rt1", -1);
        verify(availabilityService).changeTotalCountForRoomType("rt2", 1);
    }

    @Test
    void updateRoom_ShouldThrow_WhenRoomNotFound() {
        when(roomRepository.findById("r404")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                roomService.updateRoom("r404", testRoom));
    }

    // ─────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────

    @Test
    void deleteRoom_ShouldRemoveBookingsAndDecreaseAvailability() {
        when(roomRepository.findById("r1")).thenReturn(Optional.of(testRoom));

        roomService.deleteRoom("r1");

        verify(bookingRepository).deleteAllByRoomIdIn(List.of("r1"));
        verify(availabilityService).changeTotalCountForRoomType("rt1", -1);
        verify(roomRepository).delete(testRoom);
    }

    @Test
    void deleteRoom_ShouldThrow_WhenRoomNotFound() {
        when(roomRepository.findById("r404")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () ->
                roomService.deleteRoom("r404"));
    }
}
