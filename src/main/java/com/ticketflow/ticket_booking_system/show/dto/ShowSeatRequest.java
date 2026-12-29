package com.ticketflow.ticket_booking_system.show.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ShowSeatRequest(

        @NotNull
        @Positive
        Long showId,

        @NotNull
        @Positive
        Long seatId,

        @NotNull
        @Positive
        @Digits(integer = 8, fraction = 2)
        BigDecimal price

) {
}