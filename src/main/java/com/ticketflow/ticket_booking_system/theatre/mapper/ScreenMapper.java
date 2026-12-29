package com.ticketflow.ticket_booking_system.theatre.mapper;

import com.ticketflow.ticket_booking_system.theatre.dto.ScreenRequest;
import com.ticketflow.ticket_booking_system.theatre.dto.ScreenResponse;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import com.ticketflow.ticket_booking_system.theatre.entity.Theatre;
import org.springframework.stereotype.Component;

@Component
public class ScreenMapper {

    public Screen toEntity(ScreenRequest request, Theatre theatre) {
        Screen screen = new Screen();

        screen.setName(request.name());
        screen.setTheatre(theatre);
        screen.setScreenType(request.screenType());

        return screen;
    }

    public ScreenResponse toResponse(Screen screen) {
        return new ScreenResponse(
                screen.getId(),
                screen.getName(),
                screen.getTheatre().getId(),
                screen.getTheatre().getName(),
                screen.getScreenType(),
                screen.getStatus(),
                screen.getCreatedAt(),
                screen.getUpdatedAt()
        );
    }
}