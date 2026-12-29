package com.ticketflow.ticket_booking_system.seat.dto;

import com.ticketflow.ticket_booking_system.seat.enums.SeatType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SeatRequest(
        @NotNull
        @Positive
        Long screenId,
        @NotBlank
        @Size(max = 10)
        String rowLabel,
        @NotNull
        @Positive
        Integer seatNumber,
        @NotNull
        SeatType seatType
) {
}
