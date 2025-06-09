package org.hotel.booker.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "room_availability")
@Data
@CompoundIndex(name = "hotel_room_date_idx", def = "{'hotelId': 1, 'roomTypeId': 1, 'date': 1}", unique = true)
public class RoomAvailability {

    @Id
    private String id;

    private String hotelId;

    private String roomTypeId;

    private LocalDate date;

    private int totalCount;

    private int bookedCount;
}
