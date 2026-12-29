package com.ticketflow.ticket_booking_system.common.exceptions;

public class ForbiddenException extends RuntimeException{
    public ForbiddenException (String message){
        super(message);
    }
}
