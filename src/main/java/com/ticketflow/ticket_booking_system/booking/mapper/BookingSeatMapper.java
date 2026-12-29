package com.ticketflow.ticket_booking_system.booking.mapper;

import com.ticketflow.ticket_booking_system.booking.dto.BookingSeatResponse;
import com.ticketflow.ticket_booking_system.booking.entity.Booking;
import com.ticketflow.ticket_booking_system.booking.entity.BookingSeat;
import com.ticketflow.ticket_booking_system.show.entity.ShowSeat;
import org.springframework.stereotype.Component;

@Component
public class BookingSeatMapper {

    public BookingSeat toEntity(Booking booking, ShowSeat showSeat) {
        BookingSeat bookingSeat = new BookingSeat();

        bookingSeat.setBooking(booking);
        bookingSeat.setShowSeat(showSeat);
        bookingSeat.setPrice(showSeat.getPrice());

        return bookingSeat;
    }

    public BookingSeatResponse toResponse(BookingSeat bookingSeat) {
        return new BookingSeatResponse(
                bookingSeat.getId(),
                bookingSeat.getShowSeat().getId(),
                bookingSeat.getShowSeat().getSeat().getId(),
                bookingSeat.getShowSeat().getSeat().getRowLabel(),
                bookingSeat.getShowSeat().getSeat().getSeatNumber(),
                bookingSeat.getShowSeat().getSeat().getSeatType(),
                bookingSeat.getPrice()
        );
    }
}