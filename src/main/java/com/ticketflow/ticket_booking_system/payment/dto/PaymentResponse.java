package com.ticketflow.ticket_booking_system.payment.dto;

import com.ticketflow.ticket_booking_system.payment.enums.PaymentMethod;
import com.ticketflow.ticket_booking_system.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(

        Long id,
        Long bookingId,
        String bookingReference,
        BigDecimal amount,
        String currency,
        PaymentStatus status,
        PaymentMethod paymentMethod,
        String gatewayOrderId,
        String gatewayPaymentId,
        String gatewayRefundId,
        LocalDateTime paidAt,
        String failureReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}