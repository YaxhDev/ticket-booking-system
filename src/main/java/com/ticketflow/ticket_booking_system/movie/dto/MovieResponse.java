package com.ticketflow.ticket_booking_system.movie.dto;

import com.ticketflow.ticket_booking_system.movie.enums.MovieStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MovieResponse (
        Long id,
        String title,
        String description,
        Integer durationMinutes,
        String languages,
        String genre,
        LocalDate releaseDate,
        String posterUrl,
        String certificate,
        MovieStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
){
}
