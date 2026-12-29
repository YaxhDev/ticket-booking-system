package com.ticketflow.ticket_booking_system.payment.mapper;

import com.ticketflow.ticket_booking_system.payment.dto.PaymentResponse;
import com.ticketflow.ticket_booking_system.payment.entity.Payment;
import com.ticketflow.ticket_booking_system.booking.entity.Booking;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {

    public Payment toEntity(Booking booking) {
        Payment payment = new Payment();

        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());

        return payment;
    }

    public PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getBooking().getBookingReference(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getPaymentMethod(),
                payment.getGatewayOrderId(),
                payment.getGatewayPaymentId(),
                payment.getGatewayRefundId(),
                payment.getPaidAt(),
                payment.getFailureReason(),
                payment.getCreatedAt(),
                payment.getUpdatedAt()
        );
    }
}