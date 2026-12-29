package com.ticketflow.ticket_booking_system.notification.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingConfirmedEvent(
        String email,
        String firstName,
        String bookingReference,
        String movieTitle,
        String theatreName,
        String screenName,
        LocalDateTime startTime,
        List<String> seats,
        BigDecimal totalAmount
) {
}
