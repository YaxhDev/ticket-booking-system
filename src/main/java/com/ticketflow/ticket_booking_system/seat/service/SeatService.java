package com.ticketflow.ticket_booking_system.seat.service;

import com.ticketflow.ticket_booking_system.common.exceptions.ConflictException;
import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.common.exceptions.BadRequestException;
import com.ticketflow.ticket_booking_system.seat.dto.SeatRequest;
import com.ticketflow.ticket_booking_system.seat.dto.SeatResponse;
import com.ticketflow.ticket_booking_system.seat.entity.Seat;
import com.ticketflow.ticket_booking_system.seat.enums.SeatStatus;
import com.ticketflow.ticket_booking_system.seat.enums.SeatType;
import com.ticketflow.ticket_booking_system.seat.mapper.SeatMapper;
import com.ticketflow.ticket_booking_system.seat.repository.SeatRepository;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import com.ticketflow.ticket_booking_system.theatre.repository.ScreenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;
    private final SeatMapper seatMapper;

    // 1. Create Seat
    @Transactional
    public SeatResponse createSeat(SeatRequest request) {

        Screen screen = screenRepository.findById(request.screenId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Screen not found"));

        if (screen.getStatus() != ScreenStatus.ACTIVE) {
            throw new ConflictException("Screen is not active");
        }

        if (screen.getTheatre().getStatus() != TheatreStatus.ACTIVE) {
            throw new   ConflictException("Theatre is not active");
        }

        if (seatRepository.existsByScreenIdAndRowLabelAndSeatNumber(
                request.screenId(),
                request.rowLabel(),
                request.seatNumber())) {
            throw new   ConflictException("Seat already exists");
        }

        Seat seat = seatMapper.toEntity(request, screen);

        Seat savedSeat = seatRepository.save(seat);

        return seatMapper.toResponse(savedSeat);
    }

    // 2. Get Seat By ID
    @Transactional(readOnly = true)
    public SeatResponse getSeatById(Long id) {

        Seat seat = seatRepository.findById(id)
                .orElseThrow(() ->
                        new     ResourceNotFoundException("Seat not found"));

        return seatMapper.toResponse(seat);
    }

    // 3. Get All Seats
    @Transactional(readOnly = true)
    public List<SeatResponse> getAllSeats() {

        return seatRepository.findAll()
                .stream()
                .map(seatMapper::toResponse)
                .toList();
    }

    // 4. Update Seat
    @Transactional
    public SeatResponse updateSeat(Long id, SeatRequest request) {

        Seat seat = seatRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seat not found"));

        if (!seat.getScreen().getId().equals(request.screenId())) {
            throw new BadRequestException("Cannot change screen");
        }

        Screen screen = seat.getScreen();

        if (screen.getStatus() != ScreenStatus.ACTIVE) {
            throw new ConflictException("Screen is not active");
        }

        if (screen.getTheatre().getStatus() != TheatreStatus.ACTIVE) {
            throw new ConflictException("Theatre is not active");
        }

        if (seatRepository.existsByScreenIdAndRowLabelAndSeatNumberAndIdNot(
                request.screenId(),
                request.rowLabel(),
                request.seatNumber(),
                id)) {

            throw new ConflictException("Seat already exists");
        }

        seat.setRowLabel(request.rowLabel());
        seat.setSeatNumber(request.seatNumber());
        seat.setSeatType(request.seatType());

        Seat updatedSeat = seatRepository.save(seat);

        return seatMapper.toResponse(updatedSeat);
    }

    // 5. Delete Seat (Soft Delete)
    @Transactional
    public void deleteSeat(Long id) {

        Seat seat = seatRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seat not found"));

        seat.setStatus(SeatStatus.INACTIVE);

        seatRepository.save(seat);
    }

    // 6. Get Seats By Screen ID
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreenId(Long screenId) {

        return seatRepository.findByScreenId(screenId)
                .stream()
                .map(seatMapper::toResponse)
                .toList();
    }

    // 7. Get Seats By Screen ID And Status
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreenIdAndStatus(
            Long screenId, SeatStatus status) {

        return seatRepository.findByScreenIdAndStatus(screenId, status)
                .stream()
                .map(seatMapper::toResponse)
                .toList();
    }

    // 8. Get Seats By Screen ID And Type
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreenIdAndType(
            Long screenId, SeatType seatType) {

        return seatRepository.findByScreenIdAndSeatType(screenId, seatType)
                .stream()
                .map(seatMapper::toResponse)
                .toList();
    }

    // 9. Get Seats By Screen ID And Row Label
    @Transactional(readOnly = true)
    public List<SeatResponse> getSeatsByScreenIdAndRowLabel(
            Long screenId, String rowLabel) {

        return seatRepository.findByScreenIdAndRowLabel(screenId, rowLabel)
                .stream()
                .map(seatMapper::toResponse)
                .toList();
    }

    // 10. Count Seats By Screen ID
    @Transactional(readOnly = true)
    public long countSeatsByScreenId(Long screenId) {

        return seatRepository.countByScreenId(screenId);
    }

    // 11. Update Seat Status
    @Transactional
    public SeatResponse updateSeatStatus(Long id, SeatStatus status) {

        Seat seat = seatRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seat not found"));

        if (status == SeatStatus.ACTIVE) {

            if (seat.getScreen().getStatus() != ScreenStatus.ACTIVE) {
                throw new ConflictException("Screen is not active");
            }

            if (seat.getScreen().getTheatre().getStatus()
                    != TheatreStatus.ACTIVE) {
                throw new ConflictException("Theatre is not active");
            }
        }

        seat.setStatus(status);

        Seat updatedSeat = seatRepository.save(seat);

        return seatMapper.toResponse(updatedSeat);
    }
}