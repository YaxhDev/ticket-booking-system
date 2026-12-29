package com.ticketflow.ticket_booking_system.show.controller;

import com.ticketflow.ticket_booking_system.show.dto.ShowSeatRequest;
import com.ticketflow.ticket_booking_system.show.dto.ShowSeatResponse;
import com.ticketflow.ticket_booking_system.show.service.ShowSeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/show-seats")
@RequiredArgsConstructor
public class ShowSeatController {

    private final ShowSeatService showSeatService;

    @PostMapping
    public ResponseEntity<ShowSeatResponse> createShowSeat(@Valid @RequestBody ShowSeatRequest request) {
        ShowSeatResponse response = showSeatService.createShowSeat(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShowSeatResponse> getShowSeatById(@PathVariable Long id) {
        ShowSeatResponse response = showSeatService.getShowSeatById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/show/{showId}")
    public ResponseEntity<List<ShowSeatResponse>> getShowSeatsByShowId(@PathVariable Long showId) {
        List<ShowSeatResponse> response = showSeatService.getShowSeatsByShowId(showId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/show/{showId}/available")
    public ResponseEntity<List<ShowSeatResponse>> getAvailableSeats(@PathVariable Long showId) {
        List<ShowSeatResponse> response = showSeatService.getAvailableSeats(showId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/price")
    public ResponseEntity<ShowSeatResponse> updateSeatPrice(@PathVariable Long id, @RequestParam BigDecimal price) {
        ShowSeatResponse response = showSeatService.updateSeatPrice(id, price);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/show/{showId}/generate")
    public ResponseEntity<List<ShowSeatResponse>> generateShowSeats(@PathVariable Long showId, @RequestParam BigDecimal price) {
        List<ShowSeatResponse> response = showSeatService.generateShowSeats(showId, price);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/show/{showId}/count")
    public ResponseEntity<Long> countTotalSeats(@PathVariable Long showId) {
        long count = showSeatService.countTotalSeats(showId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/show/{showId}/available/count")
    public ResponseEntity<Long> countAvailableSeats(@PathVariable Long showId) {
        long count = showSeatService.countAvailableSeats(showId);
        return ResponseEntity.ok(count);
    }
}
