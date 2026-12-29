package com.ticketflow.ticket_booking_system.common.exceptions;

public class PaymentGatewayException extends RuntimeException {

    public PaymentGatewayException(String message, Throwable cause) {
        super(message, cause);
    }


}