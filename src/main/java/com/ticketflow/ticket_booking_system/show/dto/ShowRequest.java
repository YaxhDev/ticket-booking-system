package com.ticketflow.ticket_booking_system.show.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record ShowRequest(

        @NotNull
        @Positive
        Long movieId,

        @NotNull
        @Positive
        Long screenId,

        @NotNull
        @Future
        LocalDateTime startTime,

        @NotNull
        @Future
        LocalDateTime endTime

) {
}