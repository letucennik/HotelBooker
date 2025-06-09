package org.hotel.booker.model;

import lombok.Data;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "room_availability")
@Data
public class RoomAvailability {

}
