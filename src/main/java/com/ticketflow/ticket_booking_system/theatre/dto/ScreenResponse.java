package com.ticketflow.ticket_booking_system.theatre.dto;

import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ScreenResponse(
        Long id,
        String name,
        Long theatreId,
        String theatreName,
        ScreenType screenType,
        ScreenStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
