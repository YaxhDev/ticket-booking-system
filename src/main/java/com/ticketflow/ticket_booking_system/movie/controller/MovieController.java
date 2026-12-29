package com.ticketflow.ticket_booking_system.movie.controller;

import com.ticketflow.ticket_booking_system.movie.dto.MovieRequest;
import com.ticketflow.ticket_booking_system.movie.dto.MovieResponse;
import com.ticketflow.ticket_booking_system.movie.enums.MovieStatus;
import com.ticketflow.ticket_booking_system.movie.service.MovieService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    // 1. Create Movie

    @PostMapping
    public ResponseEntity<MovieResponse> createMovie(@Valid @RequestBody MovieRequest request) {
        MovieResponse response = movieService.createMovie(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    // 2. Get Movie By ID

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        MovieResponse response = movieService.getMovieById(id);
        return ResponseEntity.ok(response);
    }


    // 3. Get All Movies
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        List<MovieResponse> response = movieService.getAllMovies();
        return ResponseEntity.ok(response);
    }


    // 4. Update Movie
    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> updateMovie(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
        MovieResponse response = movieService.updateMovie(id, request);
        return ResponseEntity.ok(response);
    }


    // 5. Delete Movie
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }


    // 6. Search Movies
    @GetMapping("/search")
    public ResponseEntity<List<MovieResponse>> searchMovies(@RequestParam String title) {
        List<MovieResponse> response = movieService.searchMovies(title);
        return ResponseEntity.ok(response);
    }


    // 7. Get Movies By Status

    @GetMapping("/status")
    public ResponseEntity<List<MovieResponse>> getMoviesByStatus(
            @RequestParam MovieStatus status) {
        List<MovieResponse> response =
                movieService.getMoviesByStatus(status);
        return ResponseEntity.ok(response);
    }


    // 8. Update Movie Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<MovieResponse> updateMovieStatus(
            @PathVariable Long id,
            @RequestParam MovieStatus status) {
        MovieResponse response =
                movieService.updateMovieStatus(id, status);
        return ResponseEntity.ok(response);
    }
}