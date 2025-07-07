package org.hotel.booker.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;

@Document(collection = "bookings")
@Data
public class Booking {

    @Id
    private String id;

    @Indexed
    private String roomTypeId;

    @Indexed
    private String hotelId;

    @Indexed
    private String userId;

    @Indexed
    private LocalDate checkInDate;

    @Indexed
    private LocalDate checkOutDate;

    private String roomId;

    private BookingStatus status;

    private BigDecimal finalCost;
}
