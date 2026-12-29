package com.ticketflow.ticket_booking_system.show.mapper;

import com.ticketflow.ticket_booking_system.show.dto.ShowSeatRequest;
import com.ticketflow.ticket_booking_system.show.dto.ShowSeatResponse;
import com.ticketflow.ticket_booking_system.show.entity.ShowSeat;
import com.ticketflow.ticket_booking_system.show.entity.Show;
import com.ticketflow.ticket_booking_system.seat.entity.Seat;
import org.springframework.stereotype.Component;

@Component
public class ShowSeatMapper {

    public ShowSeat toEntity(ShowSeatRequest request, Show show, Seat seat) {
        ShowSeat showSeat = new ShowSeat();

        showSeat.setShow(show);
        showSeat.setSeat(seat);
        showSeat.setPrice(request.price());

        return showSeat;
    }

    public ShowSeatResponse toResponse(ShowSeat showSeat) {
        return new ShowSeatResponse(
                showSeat.getId(),
                showSeat.getShow().getId(),
                showSeat.getSeat().getId(),
                showSeat.getSeat().getRowLabel(),
                showSeat.getSeat().getSeatNumber(),
                showSeat.getSeat().getSeatType(),
                showSeat.getPrice(),
                showSeat.getStatus(),
                showSeat.getLockedUntil()
        );
    }
}