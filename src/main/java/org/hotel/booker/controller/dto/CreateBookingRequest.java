package org.hotel.booker.controller.dto;

import lombok.Data;

import javax.validation.constraints.FutureOrPresent;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class CreateBookingRequest {

    @NotBlank(message = "Room Type ID cannot be blank")
    private String roomTypeId;

    @NotNull(message = "Check-in date cannot be null")
    @FutureOrPresent(message = "Check-in date cannot be in the past")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date cannot be null")
    private LocalDate checkOutDate;

    // Можно добавить кастомную валидацию, чтобы checkOutDate > checkInDate,
    // но для простоты пока оставим это на уровне сервиса.
}
