package com.ticketflow.ticket_booking_system.booking.service;

import com.ticketflow.ticket_booking_system.booking.dto.BookingRequest;
import com.ticketflow.ticket_booking_system.booking.dto.BookingResponse;
import com.ticketflow.ticket_booking_system.booking.dto.BookingSeatResponse;
import com.ticketflow.ticket_booking_system.booking.entity.Booking;
import com.ticketflow.ticket_booking_system.booking.entity.BookingSeat;
import com.ticketflow.ticket_booking_system.booking.enums.BookingStatus;
import com.ticketflow.ticket_booking_system.booking.mapper.BookingMapper;
import com.ticketflow.ticket_booking_system.booking.mapper.BookingSeatMapper;
import com.ticketflow.ticket_booking_system.booking.repository.BookingRepository;
import com.ticketflow.ticket_booking_system.booking.repository.BookingSeatRepository;
import com.ticketflow.ticket_booking_system.show.entity.Show;
import com.ticketflow.ticket_booking_system.show.entity.ShowSeat;
import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;
import com.ticketflow.ticket_booking_system.show.enums.ShowSeatStatus;
import com.ticketflow.ticket_booking_system.show.repository.ShowRepository;
import com.ticketflow.ticket_booking_system.show.repository.ShowSeatRepository;
import com.ticketflow.ticket_booking_system.user.entity.User;
import com.ticketflow.ticket_booking_system.user.enums.AccountStatus;
import com.ticketflow.ticket_booking_system.user.repository.UserRepository;
import com.ticketflow.ticket_booking_system.seat.enums.SeatStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import com.ticketflow.ticket_booking_system.movie.enums.MovieStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.common.exceptions.ForbiddenException;
import com.ticketflow.ticket_booking_system.common.exceptions.ConflictException;
import com.ticketflow.ticket_booking_system.common.exceptions.BadRequestException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;
    private final BookingSeatMapper bookingSeatMapper;


    // 1. Create Booking
    @Transactional
    public BookingResponse createBooking(
            Long userId, BookingRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException(
                    "User account is not active");
        }
        Show show = showRepository.findById(request.showId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));
        if (show.getStatus() != ShowStatus.SCHEDULED) {
            throw new ConflictException(
                    "Show is not scheduled");
        }
        if (show.getMovie().getStatus() == MovieStatus.INACTIVE
                || show.getScreen().getStatus() != ScreenStatus.ACTIVE
                || show.getScreen().getTheatre().getStatus()
                != TheatreStatus.ACTIVE) {
            throw new ConflictException(
                    "Show is not available for booking");
        }
        List<Long> showSeatIds = request.showSeatIds();
        if (showSeatIds == null || showSeatIds.isEmpty()
                || showSeatIds.size() > 10) {
            throw new BadRequestException(
                    "Select between 1 and 10 seats");
        }
        if (showSeatIds.stream()
                .anyMatch(id -> id == null || id <= 0)) {
            throw new BadRequestException("Invalid seat ID");
        }
        if (new HashSet<>(showSeatIds).size()
                != showSeatIds.size()) {
            throw new BadRequestException(
                    "Duplicate seats are not allowed");
        }
        List<ShowSeat> showSeats = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        // Sorted IDs help reduce database deadlocks.
        List<Long> sortedIds = showSeatIds.stream()
                .sorted()
                .toList();
        for (Long showSeatId : sortedIds) {
            ShowSeat showSeat = showSeatRepository
                    .findByIdForUpdate(showSeatId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Show seat not found"));
            if (!showSeat.getShow().getId()
                    .equals(show.getId())) {
                throw new BadRequestException(
                        "Seat does not belong to this show");
            }
            if (showSeat.getStatus()
                    != ShowSeatStatus.AVAILABLE) {
                throw new ConflictException(
                        "Selected seat is not available");
            }
            if (showSeat.getSeat().getStatus()
                    != SeatStatus.ACTIVE) {
                throw new ConflictException(
                        "Physical seat is not active");
            }
            totalAmount = totalAmount.add(showSeat.getPrice());
            showSeats.add(showSeat);
        }
        LocalDateTime now = LocalDateTime.now();
        if (!show.getStartTime().isAfter(now)) {
            throw new ConflictException(
                    "Show has already started");
        }
        if (totalAmount.compareTo(
                new BigDecimal("99999999.99")) > 0) {
            throw new BadRequestException(
                    "Booking amount exceeds allowed limit");
        }
        String bookingReference = generateBookingReference();
        LocalDateTime expiresAt = now.plusMinutes(5);
        if (expiresAt.isAfter(show.getStartTime())) {
            expiresAt = show.getStartTime();
        }
        Booking booking = bookingMapper.toEntity(
                user,
                show,
                bookingReference,
                totalAmount,
                expiresAt
        );
        booking.setStatus(BookingStatus.PENDING);
        Booking savedBooking = bookingRepository.save(booking);
        List<BookingSeat> bookingSeats = new ArrayList<>();
        for (ShowSeat showSeat : showSeats) {
            showSeat.setStatus(ShowSeatStatus.LOCKED);
            showSeat.setLockedUntil(expiresAt);
            BookingSeat bookingSeat =
                    bookingSeatMapper.toEntity(
                            savedBooking, showSeat);
            bookingSeats.add(bookingSeat);
        }
        showSeatRepository.saveAll(showSeats);
        bookingSeatRepository.saveAll(bookingSeats);
        return buildBookingResponse(savedBooking);
    }
    // 2. Get Booking By ID

    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));
        return buildBookingResponse(booking);
    }

    // 3. Get Booking By Reference

    @Transactional(readOnly = true)
    public BookingResponse getBookingByReference(
            String bookingReference) {
        Booking booking = bookingRepository
                .findByBookingReference(bookingReference)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));
        return buildBookingResponse(booking);
    }


    // 4. Get All Bookings
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll()
                .stream()
                .map(this::buildBookingResponse)
                .toList();
    }


    // 5. Get Bookings By User ID

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByUserId(
            Long userId) {
        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::buildBookingResponse)
                .toList();
    }


    // 6. Get Bookings By Show ID

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByShowId(
            Long showId) {
        return bookingRepository.findByShowId(showId)
                .stream()
                .map(this::buildBookingResponse)
                .toList();
    }


    // 7. Get Bookings By Status

    @Transactional(readOnly = true)
    public List<BookingResponse> getBookingsByStatus(
            BookingStatus status) {
        return bookingRepository.findByStatus(status)
                .stream()
                .map(this::buildBookingResponse)
                .toList();
    }


    // 8. Cancel Booking

    @Transactional
    public void cancelBooking(Long id, Long userId) {
        Booking booking = bookingRepository
                .findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException(
                    "You cannot cancel this booking");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ConflictException(
                    "Only pending bookings can be cancelled");
        }
        releaseBookingSeats(booking);
        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
    }


    // 9. Expire Pending Bookings
    @Transactional
    public void expirePendingBookings() {

        List<Long> expiredBookingIds =
                bookingRepository.findExpiredBookingIds(
                        BookingStatus.PENDING,
                        LocalDateTime.now()
                );

        for (Long bookingId : expiredBookingIds) {

            Booking booking = bookingRepository
                    .findByIdForUpdate(bookingId)
                    .orElse(null);

            if (booking == null) {
                continue;
            }

            if (booking.getStatus() != BookingStatus.PENDING
                    || booking.getExpiresAt().isAfter(LocalDateTime.now())) {
                continue;
            }

            releaseBookingSeats(booking);

            booking.setStatus(BookingStatus.EXPIRED);

            bookingRepository.save(booking);
        }
    }


    // Helper Method 1: Release Seats
    private void releaseBookingSeats(Booking booking) {

        List<Long> seatIds = bookingSeatRepository
                .findByBookingId(booking.getId())
                .stream()
                .map(seat -> seat.getShowSeat().getId())
                .sorted()
                .toList();

        for (Long seatId : seatIds) {

            ShowSeat showSeat = showSeatRepository
                    .findByIdForUpdate(seatId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Show seat not found"));

            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
                    && Objects.equals(
                    showSeat.getLockedUntil(),
                    booking.getExpiresAt())) {

                showSeat.setStatus(ShowSeatStatus.AVAILABLE);
                showSeat.setLockedUntil(null);

                showSeatRepository.save(showSeat);
            }
        }
    }


    // Helper Method 2: Generate Booking Reference
    private String generateBookingReference() {
        return "TF-" + UUID.randomUUID();
    }

    // Helper Method 3: Build Booking Response
    private BookingResponse buildBookingResponse(
            Booking booking) {
        List<BookingSeatResponse> seats =
                bookingSeatRepository
                        .findByBookingId(booking.getId())
                        .stream()
                        .map(bookingSeatMapper::toResponse)
                        .toList();
        return bookingMapper.toResponse(booking, seats);
    }
}