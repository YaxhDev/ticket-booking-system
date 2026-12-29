package com.ticketflow.ticket_booking_system.booking.dto;

import com.ticketflow.ticket_booking_system.booking.enums.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(

        Long id,
        String bookingReference,
        Long userId,
        Long showId,
        String movieTitle,
        String theatreName,
        String screenName,
        LocalDateTime startTime,
        BigDecimal totalAmount,
        BookingStatus status,
        List<BookingSeatResponse> seats,
        LocalDateTime expiresAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}