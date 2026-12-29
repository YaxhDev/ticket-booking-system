
package com.ticketflow.ticket_booking_system.seat.controller;

import com.ticketflow.ticket_booking_system.seat.dto.SeatRequest;
import com.ticketflow.ticket_booking_system.seat.dto.SeatResponse;
import com.ticketflow.ticket_booking_system.seat.enums.SeatStatus;
import com.ticketflow.ticket_booking_system.seat.enums.SeatType;
import com.ticketflow.ticket_booking_system.seat.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @PostMapping
    public ResponseEntity<SeatResponse> createSeat(@Valid @RequestBody SeatRequest request) {
        SeatResponse response = seatService.createSeat(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SeatResponse> getSeatById(@PathVariable Long id) {
        SeatResponse response = seatService.getSeatById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<SeatResponse>> getAllSeats() {
        List<SeatResponse> response = seatService.getAllSeats();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SeatResponse> updateSeat(@PathVariable Long id, @Valid @RequestBody SeatRequest request) {
        SeatResponse response = seatService.updateSeat(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeat(@PathVariable Long id) {
        seatService.deleteSeat(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/screen/{screenId}")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreenId(@PathVariable Long screenId) {
        List<SeatResponse> response = seatService.getSeatsByScreenId(screenId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/screen/{screenId}/status")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreenIdAndStatus(@PathVariable Long screenId, @RequestParam SeatStatus status) {
        List<SeatResponse> response = seatService.getSeatsByScreenIdAndStatus(screenId, status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/screen/{screenId}/type")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreenIdAndType(@PathVariable Long screenId, @RequestParam SeatType seatType) {
        List<SeatResponse> response = seatService.getSeatsByScreenIdAndType(screenId, seatType);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/screen/{screenId}/row")
    public ResponseEntity<List<SeatResponse>> getSeatsByScreenIdAndRowLabel(@PathVariable Long screenId, @RequestParam String rowLabel) {
        List<SeatResponse> response = seatService.getSeatsByScreenIdAndRowLabel(screenId, rowLabel);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/screen/{screenId}/count")
    public ResponseEntity<Long> countSeatsByScreenId(@PathVariable Long screenId) {
        long count = seatService.countSeatsByScreenId(screenId);
        return ResponseEntity.ok(count);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<SeatResponse> updateSeatStatus(@PathVariable Long id, @RequestParam SeatStatus status) {
        SeatResponse response = seatService.updateSeatStatus(id, status);
        return ResponseEntity.ok(response);
    }
}
