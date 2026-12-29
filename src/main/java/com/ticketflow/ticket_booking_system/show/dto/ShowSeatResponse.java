package com.ticketflow.ticket_booking_system.show.dto;

import com.ticketflow.ticket_booking_system.seat.enums.SeatType;
import com.ticketflow.ticket_booking_system.show.enums.ShowSeatStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowSeatResponse(

        Long id,
        Long showId,
        Long seatId,
        String rowLabel,
        Integer seatNumber,
        SeatType seatType,
        BigDecimal price,
        ShowSeatStatus status,
        LocalDateTime lockedUntil

) {
}