package com.ticketflow.ticket_booking_system.common.exceptions;

public class ConflictException extends RuntimeException{
    public ConflictException (String message){
        super(message);
    }
}
