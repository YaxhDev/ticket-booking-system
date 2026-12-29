package com.ticketflow.ticket_booking_system.booking.dto;

import com.ticketflow.ticket_booking_system.seat.enums.SeatType;

import java.math.BigDecimal;

public record BookingSeatResponse(

        Long id,
        Long showSeatId,
        Long seatId,
        String rowLabel,
        Integer seatNumber,
        SeatType seatType,
        BigDecimal price

) {
}