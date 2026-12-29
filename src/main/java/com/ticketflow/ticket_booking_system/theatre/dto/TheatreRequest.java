package com.ticketflow.ticket_booking_system.theatre.dto;

public record TheatreRequest (
        String name,
        String address,
        String city,
        String state,
        String pincode
){
}
