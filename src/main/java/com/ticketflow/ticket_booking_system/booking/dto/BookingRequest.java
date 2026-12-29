package com.ticketflow.ticket_booking_system.booking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BookingRequest(

        @NotNull
        @Positive
        Long showId,

        @NotEmpty
        @Size(max = 10)
        List<@NotNull @Positive Long> showSeatIds

) {
}