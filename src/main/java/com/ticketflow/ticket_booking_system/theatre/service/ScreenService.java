package com.ticketflow.ticket_booking_system.theatre.service;

import com.ticketflow.ticket_booking_system.theatre.dto.ScreenRequest;
import com.ticketflow.ticket_booking_system.theatre.dto.ScreenResponse;
import com.ticketflow.ticket_booking_system.theatre.dto.TheatreResponse;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import com.ticketflow.ticket_booking_system.theatre.entity.Theatre;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenType;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import com.ticketflow.ticket_booking_system.theatre.mapper.ScreenMapper;
import com.ticketflow.ticket_booking_system.theatre.repository.ScreenRepository;
import com.ticketflow.ticket_booking_system.theatre.repository.TheatreRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ScreenService {
    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenMapper screenMapper;

    @Transactional
    public ScreenResponse createScreen(ScreenRequest request){
        Theatre theatre = theatreRepository.findById(request.theatreId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Theatre not found"));
        if (theatre.getStatus() != TheatreStatus.ACTIVE) {
            throw new IllegalArgumentException("Theatre is not active");
        }
        if (screenRepository.existsByTheatreIdAndName(
                request.theatreId(), request.name())) {
            throw new IllegalArgumentException("Screen already exists");
        }
        Screen screen = screenMapper.toEntity(request, theatre);
        Screen savedScreen = screenRepository.save(screen);
        return screenMapper.toResponse(savedScreen);
    }

    @Transactional
    public ScreenResponse getScreenById(Long id){
        Screen screen= screenRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Screen not found"));
        return screenMapper.toResponse(screen);
    }

    @Transactional
    public List<ScreenResponse> getAllScreen(){
        return screenRepository.findAll()
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }

    @Transactional
    public ScreenResponse updateScreen(Long id,ScreenRequest request){
        Screen screen=screenRepository.findById(id)
                .orElseThrow(() ->new IllegalArgumentException("Screen not found "));
        if (!screen.getTheatre().getId().equals(request.theatreId())){
                throw new IllegalArgumentException("Cannot change theatre");
        }
        Theatre theatre = screen.getTheatre();
        if (theatre.getStatus() != TheatreStatus.ACTIVE) {
            throw new IllegalArgumentException("Theatre is not active");
        }
        if (screenRepository.existsByTheatreIdAndNameAndIdNot(
                theatre.getId(), request.name(), id)) {

            throw new IllegalArgumentException("Screen already exists");
        }
        screen.setName(request.name());
        screen.setScreenType(request.screenType());
        Screen updatedScreen = screenRepository.save(screen);
        return screenMapper.toResponse(updatedScreen);
    }

    @Transactional
    public void deleteScreen(Long id){
        Screen screen= screenRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Screen not found "));
        screen.setStatus(ScreenStatus.INACTIVE);
        screenRepository.save(screen);

    }

    @Transactional
    public List<ScreenResponse> getScreensByTheatreId(Long theatreId){
        return screenRepository.findByTheatreId(theatreId)
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<ScreenResponse> getScreenByType(ScreenType screenType){
        return screenRepository.findByScreenType(screenType)
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<ScreenResponse> getScreensByStatus(ScreenStatus screenStatus){
        return screenRepository.findByStatus(screenStatus)
                .stream()
                .map(screenMapper::toResponse)
                .toList();
    }

    @Transactional
    public ScreenResponse updateScreenStatus(Long id, ScreenStatus status) {
        Screen screen = screenRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Screen not found"));
        if (status == ScreenStatus.ACTIVE &&
                screen.getTheatre().getStatus() != TheatreStatus.ACTIVE) {
            throw new IllegalArgumentException("Theatre is not active");
        }
        screen.setStatus(status);
        Screen updatedScreen = screenRepository.save(screen);
        return screenMapper.toResponse(updatedScreen);
    }

}
