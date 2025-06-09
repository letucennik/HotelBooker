package org.hotel.booker.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "rooms")
@Data
@CompoundIndex(name = "hotel_room_type_idx", def = "{'hotelId': 1, 'roomTypeId': 1}")
public class Room {

    @Id
    private String id;

    @Indexed
    private String hotelId;

    private String roomTypeId;

    private String name;

    private String description;

    private RoomStatus roomStatus;

    private String imageURL;

}
