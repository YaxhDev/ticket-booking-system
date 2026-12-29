package com.ticketflow.ticket_booking_system.show.dto;

import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;

import java.time.LocalDateTime;

public record ShowResponse(

        Long id,
        Long movieId,
        String movieTitle,
        Long screenId,
        String screenName,
        Long theatreId,
        String theatreName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        ShowStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}