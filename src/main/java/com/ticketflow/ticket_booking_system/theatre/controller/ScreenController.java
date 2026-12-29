package com.ticketflow.ticket_booking_system.theatre.controller;

import com.ticketflow.ticket_booking_system.theatre.dto.ScreenRequest;
import com.ticketflow.ticket_booking_system.theatre.dto.ScreenResponse;
import com.ticketflow.ticket_booking_system.theatre.dto.TheatreResponse;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenType;
import com.ticketflow.ticket_booking_system.theatre.service.ScreenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/screens")
public class ScreenController {
    private final ScreenService screenService;

    @PostMapping
    public ResponseEntity<ScreenResponse> createScreen(@Valid @RequestBody ScreenRequest request){
        ScreenResponse response=screenService.createScreen(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScreenResponse> getScreenById(@PathVariable Long id){
        ScreenResponse response=screenService.getScreenById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<ScreenResponse>> getAllScreen(){
        List<ScreenResponse>  response=screenService.getAllScreen();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ScreenResponse> updateScreen(@PathVariable Long id,@Valid @RequestBody ScreenRequest request ){
        ScreenResponse response=screenService.updateScreen(id,request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ScreenResponse> deleteScreen(@PathVariable Long id){
        screenService.deleteScreen(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/theatre/{theatreId}")
    public ResponseEntity<List<ScreenResponse>> getScreensByTheatreId(@PathVariable Long theatreId) {
        List<ScreenResponse> response = screenService.getScreensByTheatreId(theatreId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/type")
    public ResponseEntity<List<ScreenResponse>> getScreensByType(@RequestParam ScreenType screenType) {
        List<ScreenResponse> response = screenService.getScreenByType(screenType);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/status")
    public ResponseEntity<List<ScreenResponse>> getScreensByStatus(@RequestParam ScreenStatus status) {
        List<ScreenResponse> response = screenService.getScreensByStatus(status);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ScreenResponse> updateScreenStatus(@PathVariable Long id, @RequestParam ScreenStatus status) {
        ScreenResponse response = screenService.updateScreenStatus(id, status);
        return ResponseEntity.ok(response);
    }

}
