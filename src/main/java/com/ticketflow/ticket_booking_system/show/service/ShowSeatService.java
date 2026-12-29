package com.ticketflow.ticket_booking_system.show.service;

import com.ticketflow.ticket_booking_system.seat.entity.Seat;
import com.ticketflow.ticket_booking_system.seat.enums.SeatStatus;
import com.ticketflow.ticket_booking_system.seat.repository.SeatRepository;
import com.ticketflow.ticket_booking_system.show.dto.ShowSeatRequest;
import com.ticketflow.ticket_booking_system.show.dto.ShowSeatResponse;
import com.ticketflow.ticket_booking_system.show.entity.Show;
import com.ticketflow.ticket_booking_system.show.entity.ShowSeat;
import com.ticketflow.ticket_booking_system.show.enums.ShowSeatStatus;
import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;
import com.ticketflow.ticket_booking_system.show.mapper.ShowSeatMapper;
import com.ticketflow.ticket_booking_system.show.repository.ShowRepository;
import com.ticketflow.ticket_booking_system.show.repository.ShowSeatRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.common.exceptions.BadRequestException;
import com.ticketflow.ticket_booking_system.common.exceptions.ConflictException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowSeatService {
    private final ShowSeatRepository showSeatRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatMapper showSeatMapper;

    @Transactional
    public ShowSeatResponse createShowSeat(ShowSeatRequest request){
        Show show=showRepository.findById(request.showId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));
        if(show.getStatus()!= ShowStatus.SCHEDULED){
            throw new ConflictException("Show is not scheduled");
        }
        if (!show.getStartTime().isAfter(LocalDateTime.now())){
            throw new ConflictException("show has alerady started");
        }
        Seat seat=seatRepository.findById(request.seatId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seat not found"));
        if (seat.getStatus()!= SeatStatus.ACTIVE){
            throw new ConflictException("Seat is not active");
        }
        if (!show.getScreen().getId().equals(seat.getScreen().getId())) {
            throw new BadRequestException("Seat does not belong to the show screen");
        }
        boolean seatExists = showSeatRepository
                .existsByShowIdAndSeatId(
                        request.showId(), request.seatId());
        if (seatExists) {
            throw new ConflictException(
                    "Seat already assigned to this show");
        }
        if (request.price() == null || request.price().signum() <= 0) {
            throw new BadRequestException("Price must be positive");
        }
        ShowSeat showSeat = showSeatMapper.toEntity(request, show, seat);
        showSeatRepository.save(showSeat);
        return showSeatMapper.toResponse(showSeat);
    }

    @Transactional
    public ShowSeatResponse getShowSeatById(Long id){
        ShowSeat showSeat=showSeatRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show seat not found"));
        return showSeatMapper.toResponse(showSeat);
    }

    @Transactional
    public List<ShowSeatResponse> getShowSeatsByShowId(Long showId){
        return showSeatRepository.findByShowId(showId)
                .stream()
                .map(showSeatMapper::toResponse)
                .toList();
    }
    @Transactional
    public List<ShowSeatResponse> getAvailableSeats(Long showId) {
        return showSeatRepository
                .findByShowIdAndStatus(showId, ShowSeatStatus.AVAILABLE)
                .stream()
                .map(showSeatMapper::toResponse)
                .toList();
    }
    @Transactional
    public ShowSeatResponse updateSeatPrice(Long id, BigDecimal price) {
        ShowSeat showSeat = showSeatRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show seat not found"));
        if (showSeat.getShow().getStatus() != ShowStatus.SCHEDULED) {
            throw new ConflictException("Show is not scheduled");
        }
        if (!showSeat.getShow().getStartTime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Show has already started");
        }
        if (showSeat.getStatus() != ShowSeatStatus.AVAILABLE) {
            throw new ConflictException("Seat is not available");
        }
        if (price == null || price.signum() <= 0) {
            throw new BadRequestException("Price must be positive");
        }
        showSeat.setPrice(price);
        showSeatRepository.save(showSeat);
        return showSeatMapper.toResponse(showSeat);
    }

    @Transactional
    public long countAvailableSeats(Long showId) {
        return showSeatRepository.countByShowIdAndStatus(
                showId, ShowSeatStatus.AVAILABLE);
    }

    @Transactional
    public long countTotalSeats(Long showId) {
        return showSeatRepository.countByShowId(showId);
    }

    @Transactional
    public List<ShowSeatResponse> generateShowSeats(
            Long showId, BigDecimal price) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found"));
        if (show.getStatus() != ShowStatus.SCHEDULED) {
            throw new ConflictException("Show is not scheduled");
        }
        if (!show.getStartTime().isAfter(LocalDateTime.now())) {
            throw new ConflictException("Show has already started");
        }
        if (price == null || price.signum() <= 0) {
            throw new BadRequestException("Price must be positive");
        }
        Long screenId = show.getScreen().getId();
        List<Seat> seats = seatRepository
                .findByScreenIdAndStatus(screenId, SeatStatus.ACTIVE);
        if (seats.isEmpty()) {
            throw new ConflictException("No active seats found");
        }
        List<ShowSeat> showSeats = new ArrayList<>();
        for (Seat seat : seats) {
            boolean seatExists = showSeatRepository
                    .existsByShowIdAndSeatId(showId, seat.getId());
            if (seatExists) {
                continue;
            }
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(show);
            showSeat.setSeat(seat);
            showSeat.setPrice(price);
            showSeat.setStatus(ShowSeatStatus.AVAILABLE);
            showSeats.add(showSeat);
        }
        return showSeatRepository.saveAll(showSeats)
                .stream()
                .map(showSeatMapper::toResponse)
                .toList();
    }



}