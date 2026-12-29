package com.ticketflow.ticket_booking_system.booking.mapper;

import com.ticketflow.ticket_booking_system.booking.dto.BookingResponse;
import com.ticketflow.ticket_booking_system.booking.dto.BookingSeatResponse;
import com.ticketflow.ticket_booking_system.booking.entity.Booking;
import com.ticketflow.ticket_booking_system.user.entity.User;
import com.ticketflow.ticket_booking_system.show.entity.Show;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class BookingMapper {

    public Booking toEntity(
            User user,
            Show show,
            String bookingReference,
            BigDecimal totalAmount,
            LocalDateTime expiresAt
    ) {
        Booking booking = new Booking();

        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingReference(bookingReference);
        booking.setTotalAmount(totalAmount);
        booking.setExpiresAt(expiresAt);

        return booking;
    }

    public BookingResponse toResponse(
            Booking booking,
            List<BookingSeatResponse> seats
    ) {
        return new BookingResponse(
                booking.getId(),
                booking.getBookingReference(),
                booking.getUser().getId(),
                booking.getShow().getId(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getScreen().getTheatre().getName(),
                booking.getShow().getScreen().getName(),
                booking.getShow().getStartTime(),
                booking.getTotalAmount(),
                booking.getStatus(),
                seats,
                booking.getExpiresAt(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }
}