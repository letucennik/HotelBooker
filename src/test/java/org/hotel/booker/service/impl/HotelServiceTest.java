package org.hotel.booker.service.impl;

import org.hotel.booker.model.Hotel;
import org.hotel.booker.model.HotelStatus;
import org.hotel.booker.model.Room;
import org.hotel.booker.model.RoomType;
import org.hotel.booker.repository.BookingRepository;
import org.hotel.booker.repository.HotelRepository;
import org.hotel.booker.repository.RoomRepository;
import org.hotel.booker.repository.RoomTypeRepository;
import org.hotel.booker.service.RoomAvailabilityService;
import org.hotel.booker.service.exception.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private RoomTypeRepository roomTypeRepository;
    @Mock
    private BookingRepository bookingRepository;
    @Mock
    private RoomAvailabilityService availabilityService;

    @InjectMocks
    private HotelServiceImpl hotelService;

    private Hotel testHotel;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        testHotel = new Hotel();
        testHotel.setId("h1");
        testHotel.setName("Test Hotel");
        testHotel.setAddress("Test Address");
        testHotel.setDescription("Description");
        testHotel.setStatus(HotelStatus.ACTIVE);
    }

    @Test
    void createHotel_ShouldSaveAndReturnHotel() {
        when(hotelRepository.save(any(Hotel.class))).thenReturn(testHotel);

        Hotel result = hotelService.createHotel(testHotel);

        assertEquals("Test Hotel", result.getName());
        verify(hotelRepository).save(testHotel);
    }

    @Test
    void getHotelById_ShouldReturnHotel_WhenExistsAndActive() {
        when(hotelRepository.findById("h1")).thenReturn(Optional.of(testHotel));

        Hotel found = hotelService.getHotelById("h1");

        assertNotNull(found);
        assertEquals("h1", found.getId());
        assertEquals(HotelStatus.ACTIVE, found.getStatus());
    }

    @Test
    void getHotelById_ShouldThrow_WhenHotelDeleted() {
        testHotel.setStatus(HotelStatus.DELETED);
        when(hotelRepository.findById("h1")).thenReturn(Optional.of(testHotel));

        assertThrows(NotFoundException.class, () -> hotelService.getHotelById("h1"));
    }

    @Test
    void getHotelById_ShouldThrow_WhenHotelNotFound() {
        when(hotelRepository.findById("h404")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> hotelService.getHotelById("h404"));
    }

    @Test
    void getAllHotels_ShouldReturnOnlyActiveHotels() {
        PageRequest page = PageRequest.of(0, 5);
        when(hotelRepository.findAllByStatus(HotelStatus.ACTIVE, page))
                .thenReturn(new PageImpl<>(List.of(testHotel)));

        Page<Hotel> result = hotelService.getAllHotels(page);

        assertEquals(1, result.getContent().size());
        assertEquals("Test Hotel", result.getContent().get(0).getName());
    }

    @Test
    void searchHotels_ShouldReturnMatchingResults() {
        PageRequest page = PageRequest.of(0, 5);
        when(hotelRepository.findAllByStatusAndTextSearch(eq(HotelStatus.ACTIVE), eq("Test"), eq(page)))
                .thenReturn(new PageImpl<>(List.of(testHotel)));

        Page<Hotel> result = hotelService.searchHotels("Test", page);

        assertEquals(1, result.getTotalElements());
        assertEquals("Test Hotel", result.getContent().get(0).getName());
    }

    @Test
    void updateHotel_ShouldModifyExistingHotel() {
        when(hotelRepository.findById("h1")).thenReturn(Optional.of(testHotel));
        when(hotelRepository.save(any(Hotel.class))).thenAnswer(inv -> inv.getArgument(0));

        Hotel updated = new Hotel();
        updated.setName("Updated Name");
        updated.setAddress("Updated Address");
        updated.setDescription("Updated Description");

        Hotel result = hotelService.updateHotel("h1", updated);

        assertEquals("Updated Name", result.getName());
        assertEquals("Updated Address", result.getAddress());
        assertEquals("Updated Description", result.getDescription());
        verify(hotelRepository).save(testHotel);
    }

    @Test
    void deleteHotel_ShouldMarkHotelAsDeleted() {
        when(hotelRepository.findById("h1")).thenReturn(Optional.of(testHotel));

        hotelService.deleteHotel("h1");

        assertEquals(HotelStatus.DELETED, testHotel.getStatus());
        verify(hotelRepository).save(testHotel);
    }

    @Test
    void findRoomsByHotelId_ShouldDelegateToRepository() {
        PageRequest page = PageRequest.of(0, 5);
        Room room = new Room();
        room.setHotelId("h1");
        when(roomRepository.findAllByHotelId("h1", page))
                .thenReturn(new PageImpl<>(List.of(room)));

        Page<Room> result = hotelService.findRoomsByHotelId("h1", page);

        assertEquals(1, result.getContent().size());
        verify(roomRepository).findAllByHotelId("h1", page);
    }

    @Test
    void findRoomTypesByHotelId_ShouldReturnListOfRoomTypes() {
        RoomType roomType = new RoomType();
        roomType.setId("rt1");
        roomType.setHotelId("h1");
        when(roomTypeRepository.findAllByHotelId("h1"))
                .thenReturn(List.of(roomType));

        List<RoomType> result = hotelService.findRoomTypesByHotelId("h1");

        assertEquals(1, result.size());
        assertEquals("rt1", result.get(0).getId());
        verify(roomTypeRepository).findAllByHotelId("h1");
    }
}

