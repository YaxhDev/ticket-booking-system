package com.ticketflow.ticket_booking_system.seat.dto;

import com.ticketflow.ticket_booking_system.seat.enums.SeatStatus;
import com.ticketflow.ticket_booking_system.seat.enums.SeatType;
import java.time.LocalDateTime;

public record SeatResponse(
        Long id,
        Long screenId,
        String screenName,
        String rowLabel,
        Integer seatNumber,
        SeatType seatType,
        SeatStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
