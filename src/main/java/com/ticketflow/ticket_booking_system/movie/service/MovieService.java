package com.ticketflow.ticket_booking_system.movie.service;

import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.movie.dto.MovieRequest;
import com.ticketflow.ticket_booking_system.movie.dto.MovieResponse;
import com.ticketflow.ticket_booking_system.movie.entity.Movie;
import com.ticketflow.ticket_booking_system.movie.enums.MovieStatus;
import com.ticketflow.ticket_booking_system.movie.mappers.MovieMapper;
import com.ticketflow.ticket_booking_system.movie.repository.MovieRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;//Database se interaction
    private final MovieMapper movieMapper;//DTO aur Entity conversion

    // 1. Create Movie
    @Transactional
    public MovieResponse createMovie(MovieRequest request) {//Client ↔ Controller ↔ DTO ↔ Mapper ↔ Service ↔ Entity ↔ Repositor
        Movie movie = movieMapper.toEntity(request);//set
        Movie savedMovie = movieRepository.save(movie);
        return movieMapper.toResponse(savedMovie);//kya response hame dena h
    }

    // 2. Get Movie By ID
    @Transactional
    public MovieResponse getMovieById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie not found"));
        return movieMapper.toResponse(movie);
    }

    // 3. Get All Movies
    @Transactional
    public List<MovieResponse> getAllMovies() {
        return movieRepository.findAll()
                .stream()//help to reduce code
                .map(movieMapper::toResponse)
                .toList();
    }

    // 4. Update Movie
    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie not found"));
/*why we don't use movieMapper.toEntity(request) Kyunki Mapper ka toEntity() method ek naya Movie object banata hai. Lekin humein nayi movie nahi banani, existing movie update karni hai.*/
        movie.setTitle(request.title());
        movie.setDescription(request.description());
        movie.setDurationMinutes(request.durationMinutes());
        movie.setLanguage(request.language());
        movie.setGenre(request.genre());
        movie.setReleaseDate(request.releaseDate());
        movie.setPosterUrl(request.posterUrl());
        movie.setCertificate(request.certificate());
        Movie updatedMovie = movieRepository.save(movie);
        return movieMapper.toResponse(updatedMovie);
    }

    // 5. Delete Movie (Soft Delete)
    @Transactional
    public void deleteMovie(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new 	ResourceNotFoundException("Movie not found"));

        movie.setStatus(MovieStatus.INACTIVE);
        movieRepository.save(movie);
    }

    // 6. Search Movies By Title
    @Transactional
    public List<MovieResponse> searchMovies(String title) {
        return movieRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    // 7. Get Movies By Status
    @Transactional
    public List<MovieResponse> getMoviesByStatus(MovieStatus status) {
        return movieRepository.findByStatus(status)
                .stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    // 8. Update Movie Status
    @Transactional
    public MovieResponse updateMovieStatus(Long id, MovieStatus status) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() ->
                        new 	ResourceNotFoundException("Movie not found"));
        movie.setStatus(status);
        Movie updatedMovie = movieRepository.save(movie);
        return movieMapper.toResponse(updatedMovie);
    }
}
