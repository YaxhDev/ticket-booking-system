
package com.ticketflow.ticket_booking_system.show.controller;

import com.ticketflow.ticket_booking_system.show.dto.ShowRequest;
import com.ticketflow.ticket_booking_system.show.dto.ShowResponse;
import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;
import com.ticketflow.ticket_booking_system.show.service.ShowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
@RequiredArgsConstructor
public class ShowController {

    private final ShowService showService;

    @PostMapping
    public ResponseEntity<ShowResponse> createShow(@Valid @RequestBody ShowRequest request) {
        ShowResponse response = showService.createShow(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShowResponse> getShowById(@PathVariable Long id) {
        ShowResponse response = showService.getShowById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ShowResponse>> getAllShows() {
        List<ShowResponse> response = showService.getAllShows();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ShowResponse> updateShow(@PathVariable Long id, @Valid @RequestBody ShowRequest request) {
        ShowResponse response = showService.updateShow(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelShow(@PathVariable Long id) {
        showService.cancelShow(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ShowResponse>> getShowsByMovieId(@PathVariable Long movieId) {
        List<ShowResponse> response = showService.getShowsByMovieId(movieId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/screen/{screenId}")
    public ResponseEntity<List<ShowResponse>> getShowsByScreenId(@PathVariable Long screenId) {
        List<ShowResponse> response = showService.getShowsByScreenId(screenId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<List<ShowResponse>> getShowsByStatus(@RequestParam ShowStatus status) {
        List<ShowResponse> response = showService.getShowsByStatus(status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<ShowResponse>> getShowsByDateRange(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        List<ShowResponse> response = showService.getShowsByDateRange(start, end);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ShowResponse> updateShowStatus(@PathVariable Long id, @RequestParam ShowStatus status) {
        ShowResponse response = showService.updateShowStatus(id, status);
        return ResponseEntity.ok(response);
    }
}
