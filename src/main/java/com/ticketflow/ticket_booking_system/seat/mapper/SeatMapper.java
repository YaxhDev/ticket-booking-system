package com.ticketflow.ticket_booking_system.seat.mapper;

import com.ticketflow.ticket_booking_system.seat.dto.SeatRequest;
import com.ticketflow.ticket_booking_system.seat.dto.SeatResponse;
import com.ticketflow.ticket_booking_system.seat.entity.Seat;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import org.springframework.stereotype.Component;

@Component
public class SeatMapper {
    public Seat toEntity(SeatRequest request, Screen screen){
        Seat seat=new Seat();
        seat.setScreen(screen);
        seat.setRowLabel(request.rowLabel());
        seat.setSeatNumber(request.seatNumber());
        seat.setSeatType(request.seatType());
        return seat;
    }
    public SeatResponse toResponse(Seat seat){
        return new SeatResponse(
                seat.getId(),
                seat.getScreen().getId(),
                seat.getScreen().getName(),
                seat.getRowLabel(),
                seat.getSeatNumber(),
                seat.getSeatType(),
                seat.getStatus(),
                seat.getCreatedAt(),
                seat.getUpdatedAt()
        );
    }
}
