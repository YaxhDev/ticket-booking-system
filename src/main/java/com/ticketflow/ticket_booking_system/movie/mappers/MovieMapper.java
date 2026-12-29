package com.ticketflow.ticket_booking_system.movie.mappers;

import com.ticketflow.ticket_booking_system.movie.dto.MovieRequest;
import com.ticketflow.ticket_booking_system.movie.dto.MovieResponse;
import com.ticketflow.ticket_booking_system.movie.entity.Movie;
import org.springframework.stereotype.Component;

@Component
public class MovieMapper {

    public Movie toEntity(MovieRequest request) {
        Movie movie = new Movie();

        movie.setTitle(request.title());
        movie.setDescription(request.description());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setLanguage(request.language());
        movie.setGenre(request.genre());
        movie.setReleaseDate(request.releaseDate());
        movie.setPosterUrl(request.posterUrl());
        movie.setCertificate(request.certificate());
        return movie;
    }

    public MovieResponse toResponse(Movie movie) {
        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getDescription(),
                movie.getDurationMinutes(),
                movie.getLanguage(),
                movie.getGenre(),
                movie.getReleaseDate(),
                movie.getPosterUrl(),
                movie.getCertificate(),
                movie.getStatus(),
                movie.getCreatedAt(),
                movie.getUpdatedAt()
        );
    }
}