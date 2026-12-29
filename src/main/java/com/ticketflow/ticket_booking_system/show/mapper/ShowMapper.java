package com.ticketflow.ticket_booking_system.show.mapper;

import com.ticketflow.ticket_booking_system.movie.entity.Movie;
import com.ticketflow.ticket_booking_system.show.dto.ShowRequest;
import com.ticketflow.ticket_booking_system.show.dto.ShowResponse;
import com.ticketflow.ticket_booking_system.show.entity.Show;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import org.springframework.stereotype.Component;

@Component
public class ShowMapper {
    public Show toEntity(ShowRequest request, Movie movie, Screen screen){
        Show show=new Show();
        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(request.startTime());
        show.setEndTime(request.endTime());
        return show;
    }
    public ShowResponse toResponse(Show show) {
        return new ShowResponse(
                show.getId(),
                show.getMovie().getId(),
                show.getMovie().getTitle(),
                show.getScreen().getId(),
                show.getScreen().getName(),
                show.getScreen().getTheatre().getId(),
                show.getScreen().getTheatre().getName(),
                show.getStartTime(),
                show.getEndTime(),
                show.getStatus(),
                show.getCreatedAt(),
                show.getUpdatedAt()
        );
    }
}
/*
- request — timing lene ke liye.
        - movie — kaunsi movie lagani hai.
        - screen — kis screen par lagani hai.*/