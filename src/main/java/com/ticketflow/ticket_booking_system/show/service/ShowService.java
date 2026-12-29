package com.ticketflow.ticket_booking_system.show.service;

import com.ticketflow.ticket_booking_system.booking.enums.BookingStatus;
import com.ticketflow.ticket_booking_system.booking.repository.BookingRepository;
import com.ticketflow.ticket_booking_system.movie.entity.Movie;
import com.ticketflow.ticket_booking_system.movie.enums.MovieStatus;
import com.ticketflow.ticket_booking_system.movie.repository.MovieRepository;
import com.ticketflow.ticket_booking_system.show.dto.ShowRequest;
import com.ticketflow.ticket_booking_system.show.dto.ShowResponse;
import com.ticketflow.ticket_booking_system.show.entity.Show;
import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;
import com.ticketflow.ticket_booking_system.show.mapper.ShowMapper;
import com.ticketflow.ticket_booking_system.show.repository.ShowRepository;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import com.ticketflow.ticket_booking_system.theatre.repository.ScreenRepository;
import com.ticketflow.ticket_booking_system.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.common.exceptions.BadRequestException;
import com.ticketflow.ticket_booking_system.common.exceptions.ConflictException;

@Service
@RequiredArgsConstructor
public class ShowService {
    private final ShowMapper showMapper;//Entity aur DTO conversion
    private final ShowRepository showRepository;//  Show save aur fetch karna
    private final MovieRepository movieRepository;//    Movie fetch karna
    private final ScreenRepository screenRepository;//Screen fetch karna
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    @Transactional
    public ShowResponse createShow(ShowRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Movie not found"));
        if (movie.getStatus() == MovieStatus.INACTIVE) {
            throw new ConflictException("Movie is inactive");
        }
        Screen screen = screenRepository.findById(request.screenId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Screen not found"));
        if (screen.getStatus() != ScreenStatus.ACTIVE) {
            throw new ConflictException("Screen is not active");
        }
        if (screen.getTheatre().getStatus() != TheatreStatus.ACTIVE) {
            throw new ConflictException("Theatre is not active");
        }
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException(
                    "End time must be after start time");
        }
        if (!request.startTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Show start time must be in the future");
        }
        boolean overlappingShow = showRepository
                .existsByScreenIdAndStartTimeLessThanAndEndTimeGreaterThanAndStatusNot(
                        request.screenId(),
                        request.endTime(),
                        request.startTime(),
                        ShowStatus.CANCELLED
                );
        if (overlappingShow) {
            throw new ConflictException(
                    "Another show is already scheduled during this time");
        }
        Show show = showMapper.toEntity(request, movie, screen);
        Show savedShow = showRepository.save(show);
        return showMapper.toResponse(savedShow);
    }

    @Transactional
    public ShowResponse getShowById(Long id){
        Show show=showRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("show not found "));
        return showMapper.toResponse(show);
    }

    @Transactional
    public List<ShowResponse> getAllShows(){
        return showRepository.findAll()
                .stream()
                .map(showMapper :: toResponse)
                .toList();
    }

    @Transactional
    public ShowResponse updateShow(Long id, ShowRequest request) {
        Show show = showRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));
        if (show.getStatus() != ShowStatus.SCHEDULED) {
            throw new ConflictException(
                    "Only scheduled shows can be updated");
        }
        boolean confirmedBooking = bookingRepository
                .existsByShowIdAndStatus(id, BookingStatus.CONFIRMED);
        boolean pendingBooking = bookingRepository
                .existsByShowIdAndStatus(id, BookingStatus.PENDING);
        if (confirmedBooking || pendingBooking) {
            throw new ConflictException(
                    "Cannot update show with active bookings");
        }
        if (!show.getMovie().getId().equals(request.movieId())) {
            throw new BadRequestException("Cannot change movie");
        }
        if (!show.getScreen().getId().equals(request.screenId())) {
            throw new BadRequestException("Cannot change screen");
        }
        Movie movie = show.getMovie();
        Screen screen = show.getScreen();
        if (movie.getStatus() == MovieStatus.INACTIVE) {
            throw new ConflictException("Movie is inactive");
        }
        if (screen.getStatus() != ScreenStatus.ACTIVE) {
            throw new ConflictException("Screen is not active");
        }
        if (screen.getTheatre().getStatus() != TheatreStatus.ACTIVE) {
            throw new ConflictException("Theatre is not active");
        }
        if (!show.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Show has already started");
        }
        if (!request.endTime().isAfter(request.startTime())) {
            throw new BadRequestException(
                    "End time must be after start time");
        }
        if (!request.startTime().isAfter(LocalDateTime.now())) {
            throw new BadRequestException(
                    "Show start time must be in the future");
        }
        boolean overlappingShow = showRepository
                .existsByScreenIdAndStartTimeLessThanAndEndTimeGreaterThanAndStatusNotAndIdNot(
                        request.screenId(),
                        request.endTime(),
                        request.startTime(),
                        ShowStatus.CANCELLED,
                        id
                );
        if (overlappingShow) {
            throw new ConflictException(
                    "Another show is already scheduled during this time");
        }
        show.setStartTime(request.startTime());
        show.setEndTime(request.endTime());
        showRepository.save(show);
        return showMapper.toResponse(show);
    }

    @Transactional
    public void cancelShow(Long id){
        Show show=showRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));
        if (show.getStatus()!=ShowStatus.SCHEDULED){
            throw new ConflictException("Only scheduled shows can be cancelled");
        }
        if (!show.getStartTime().isAfter(LocalDateTime.now())){
            throw new ConflictException("Show has already started");
        }
        boolean confirmedBooking=bookingRepository.existsByShowIdAndStatus(id,BookingStatus.CONFIRMED);
        boolean pendingBooking=bookingRepository.existsByShowIdAndStatus(id,BookingStatus.PENDING);
        if (confirmedBooking||pendingBooking){
            throw new ConflictException("Cannot cancel show with active bookings");
        }
        show.setStatus(ShowStatus.CANCELLED);
        showRepository.save(show);
    }

    @Transactional
    public List<ShowResponse> getShowsByMovieId(Long movieId){
        return showRepository.findByMovieId(movieId)
                .stream()
                .map(showMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<ShowResponse> getShowsByScreenId(Long screenId){
        return showRepository.findByScreenId(screenId)
                .stream()
                .map(showMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<ShowResponse> getShowsByStatus(ShowStatus status){
        return showRepository.findByStatus(status)
                .stream()
                .map(showMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<ShowResponse> getShowsByDateRange(LocalDateTime start,LocalDateTime end){
        return showRepository.findByStartTimeBetween(start, end)
                .stream()
                .map(showMapper::toResponse)
                .toList();
    }

    @Transactional
    public ShowResponse updateShowStatus(Long id, ShowStatus status) {
        Show show = showRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));
        ShowStatus currentStatus = show.getStatus();
        LocalDateTime now = LocalDateTime.now();
        if (currentStatus == status) {
            return showMapper.toResponse(show);
        }
        if (currentStatus == ShowStatus.SCHEDULED
                && status == ShowStatus.ONGOING) {
            if (now.isBefore(show.getStartTime())
                    || !now.isBefore(show.getEndTime())) {
                throw new ConflictException(
                        "Show is outside its running time");
            }
        } else if (currentStatus == ShowStatus.ONGOING
                && status == ShowStatus.COMPLETED) {
            if (now.isBefore(show.getEndTime())) {
                throw new ConflictException(
                        "Show has not ended yet");
            }
        } else {
            throw new ConflictException(
                    "Invalid show status transition");
        }
        show.setStatus(status);
        showRepository.save(show);
        return showMapper.toResponse(show);
    }

}