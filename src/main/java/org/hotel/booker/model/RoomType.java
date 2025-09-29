package org.hotel.booker.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

    @NotBlank(message = "Name must not be blank")
    private String name;

    @NotNull(message = "Base cost is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Base cost must be positive")
    private BigDecimal baseCost;

    @Min(value = 1, message = "Capacity must be at least 1")
    private int capacity;
}
