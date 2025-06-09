package org.hotel.booker.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document(collection = "room_types")
@Data
public class RoomType {

    @Id
    private String id;

    @Indexed
    private String hotelId;

    private String name;

    private BigDecimal baseCost;

    private int capacity;
}
