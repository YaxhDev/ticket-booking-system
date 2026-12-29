package com.ticketflow.ticket_booking_system.theatre.controller;

import com.ticketflow.ticket_booking_system.movie.dto.MovieResponse;
import com.ticketflow.ticket_booking_system.theatre.dto.TheatreRequest;
import com.ticketflow.ticket_booking_system.theatre.dto.TheatreResponse;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import com.ticketflow.ticket_booking_system.theatre.service.TheatreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
@RequiredArgsConstructor
public class TheatreController {
    private final TheatreService theatreService;

    @PostMapping
    public ResponseEntity<TheatreResponse> createTheatre(@Valid @RequestBody TheatreRequest request){
        TheatreResponse response=theatreService.createTheatre(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TheatreResponse> getTheatreById(@PathVariable Long id){
        TheatreResponse response = theatreService.getTheatreById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TheatreResponse>> getAllTheatre(){
        List<TheatreResponse> response=theatreService.getAllTheatres();
        return  ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TheatreResponse> updateTheatre(@PathVariable Long id,@Valid @RequestBody TheatreRequest request){
        TheatreResponse response=theatreService.updateTheatre(id,request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<TheatreResponse> deleteTheatre(@PathVariable Long id){
        theatreService.deleteTheatre(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/city")
    public ResponseEntity<List<TheatreResponse>> getTheatreByCity( @RequestParam String city){
        List<TheatreResponse> response=theatreService.getTheatreByCity(city);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    public ResponseEntity<List<TheatreResponse>> searchTheatres(@RequestParam String name) {
        List<TheatreResponse> response = theatreService.searchTheatre(name);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<List<TheatreResponse>> getTheatreByStatus( @RequestParam TheatreStatus status){
        List<TheatreResponse> response=theatreService.getTheatresByStatus(status);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TheatreResponse> updateTheatreStatus(@PathVariable Long id, @RequestParam TheatreStatus status) {
        TheatreResponse response = theatreService.updateTheatreStatus(id, status);
        return ResponseEntity.ok(response);
    }


}
