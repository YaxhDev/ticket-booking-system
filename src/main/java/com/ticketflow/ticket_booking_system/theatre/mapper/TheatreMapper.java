package com.ticketflow.ticket_booking_system.theatre.mapper;

import com.ticketflow.ticket_booking_system.theatre.dto.TheatreRequest;
import com.ticketflow.ticket_booking_system.theatre.dto.TheatreResponse;
import com.ticketflow.ticket_booking_system.theatre.entity.Theatre;
import org.springframework.stereotype.Component;

@Component
public class TheatreMapper {
    public Theatre toEntity(TheatreRequest request){
        Theatre theatre=new Theatre();
        theatre.setName(request.name());
        theatre.setAddress(request.address());
        theatre.setCity(request.city());
        theatre.setState(request.state());
        theatre.setPincode(request.pincode());
        return theatre;
    }
    public TheatreResponse toResponse(Theatre theatre){
        return new TheatreResponse(
                theatre.getId(),
                theatre.getName(),
                theatre.getAddress(),
                theatre.getCity(),
                theatre.getState(),
                theatre.getPincode(),
                theatre.getStatus(),
                theatre.getCreatedAt(),
                theatre.getUpdatedAt()
        );
    }
}
