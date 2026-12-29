package com.ticketflow.ticket_booking_system.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PaymentVerificationRequest(
        @NotNull
        @Positive
        Long paymentId,
        @NotBlank
        String gatewayOrderId,
        @NotBlank
        String gatewayPaymentId,
        @NotBlank
        String signature
) {
}
