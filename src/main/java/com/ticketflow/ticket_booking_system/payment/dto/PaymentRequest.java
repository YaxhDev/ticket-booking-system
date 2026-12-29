package com.ticketflow.ticket_booking_system.payment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(

        @NotNull
        @Positive
        Long bookingId

) {
}