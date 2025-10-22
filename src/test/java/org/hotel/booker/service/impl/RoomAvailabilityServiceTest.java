package org.hotel.booker.service.impl;

import org.hotel.booker.model.RoomAvailability;
import org.hotel.booker.repository.RoomAvailabilityRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RoomAvailabilityServiceTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @Mock
    private RoomAvailabilityRepository roomAvailabilityRepository;

    @InjectMocks
    private RoomAvailabilityServiceImpl availabilityService;

    private static final String ROOM_TYPE_ID = "roomType1";
    private static final String HOTEL_ID = "hotel1";

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    

    @Test
    void deleteAvailabilityForRoomType_ShouldCallRepositoryDelete() {
        availabilityService.deleteAvailabilityForRoomType(ROOM_TYPE_ID);

        verify(roomAvailabilityRepository).deleteAllByRoomTypeId(ROOM_TYPE_ID);
    }

    @Test
    void deleteAvailabilityForHotel_ShouldBuildCorrectQuery() {
        availabilityService.deleteAvailabilityForHotel(HOTEL_ID);

        verify(mongoTemplate).remove(argThat(query -> {
            String json = query.getQueryObject().toJson();
            return json.contains("\"hotelId\"") && json.contains(HOTEL_ID);
        }), eq(RoomAvailability.class));
    }

    @Test
    void changeTotalCountForRoomType_ShouldDoNothing_WhenDeltaIsZero() {
        availabilityService.changeTotalCountForRoomType(ROOM_TYPE_ID, 0);

        verify(mongoTemplate, never()).updateMulti(any(), any(), eq(RoomAvailability.class));
    }

    @Test
    void changeTotalCountForRoomType_ShouldIncreaseTotalCount() {
        availabilityService.changeTotalCountForRoomType(ROOM_TYPE_ID, 5);

        verify(mongoTemplate).updateMulti(
                argThat(query -> query.getQueryObject().toJson().contains(ROOM_TYPE_ID)),
                argThat(update -> update.getUpdateObject().toJson().contains("\"$inc\"")),
                eq(RoomAvailability.class)
        );
    }

    @Test
    void getAvailabilityForRange_ShouldDelegateToRepository() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 5);

        List<RoomAvailability> mockResult = List.of(new RoomAvailability());
        when(roomAvailabilityRepository.findByRoomTypeIdAndDateBetween(ROOM_TYPE_ID, start, end))
                .thenReturn(mockResult);

        List<RoomAvailability> result = availabilityService.getAvailabilityForRange(ROOM_TYPE_ID, start, end);

        assertEquals(1, result.size());
        verify(roomAvailabilityRepository).findByRoomTypeIdAndDateBetween(ROOM_TYPE_ID, start, end);
    }

    @Test
    void isPeriodFullyBooked_ShouldReturnTrue_WhenRepositoryReturnsTrue() {
        LocalDate start = LocalDate.of(2024, 1, 1);
        LocalDate end = LocalDate.of(2024, 1, 10);

        when(roomAvailabilityRepository.existsFullyBookedDayInDateRange(ROOM_TYPE_ID, start, end, 1.0))
                .thenReturn(true);

        boolean result = availabilityService.isPeriodFullyBooked(ROOM_TYPE_ID, start, end);

        assertTrue(result);
        verify(roomAvailabilityRepository)
                .existsFullyBookedDayInDateRange(ROOM_TYPE_ID, start, end, 1.0);
    }

    @Test
    void isPeriodFullyBooked_ShouldReturnFalse_WhenRepositoryReturnsFalse() {
        LocalDate start = LocalDate.of(2024, 2, 1);
        LocalDate end = LocalDate.of(2024, 2, 5);

        when(roomAvailabilityRepository.existsFullyBookedDayInDateRange(ROOM_TYPE_ID, start, end, 1.0))
                .thenReturn(false);

        boolean result = availabilityService.isPeriodFullyBooked(ROOM_TYPE_ID, start, end);

        assertFalse(result);
    }

    @Test
    void ensureAvailabilityExistsForFuture_ShouldNotThrow() {
        assertDoesNotThrow(() -> availabilityService.ensureAvailabilityExistsForFuture());
    }
}
