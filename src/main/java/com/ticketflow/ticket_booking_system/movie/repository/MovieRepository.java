package com.ticketflow.ticket_booking_system.movie.repository;

import com.ticketflow.ticket_booking_system.movie.entity.Movie;
import com.ticketflow.ticket_booking_system.movie.enums.MovieStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByTitleContainingIgnoreCase(String title);
    List<Movie> findByLanguageIgnoreCase(String language);
    List<Movie> findByGenreIgnoreCase(String genre);
    List<Movie> findByStatus(MovieStatus status);
    List<Movie> findByReleaseDate(LocalDate releaseDate);
}