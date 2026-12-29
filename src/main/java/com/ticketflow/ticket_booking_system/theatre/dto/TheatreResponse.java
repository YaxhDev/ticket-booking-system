package com.ticketflow.ticket_booking_system.theatre.dto;

import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;

import java.time.LocalDateTime;

public record TheatreResponse(
        Long id,
        String name,
        String address,
        String city,
        String state,
        String pincode,
        TheatreStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
