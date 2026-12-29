package com.ticketflow.ticket_booking_system.theatre.service;

import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.movie.repository.MovieRepository;
import com.ticketflow.ticket_booking_system.theatre.dto.TheatreRequest;
import com.ticketflow.ticket_booking_system.theatre.dto.TheatreResponse;
import com.ticketflow.ticket_booking_system.theatre.entity.Theatre;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import com.ticketflow.ticket_booking_system.theatre.mapper.TheatreMapper;
import com.ticketflow.ticket_booking_system.theatre.repository.TheatreRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.data.jpa.domain.AbstractPersistable_.id;

@Service
@RequiredArgsConstructor
public class TheatreService {
    private final TheatreRepository theatreRepository;
    private final TheatreMapper theatreMapper;
    private final MovieRepository movieRepository;

    //create theatre
    @Transactional
    public TheatreResponse createTheatre(TheatreRequest request){
        Theatre theatre=theatreMapper.toEntity(request);//entity m set krna
        Theatre savedTheatre=theatreRepository.save(theatre);//repo m save krna
        return theatreMapper.toResponse(savedTheatre);//phir mapper k through
    }

    //get theatre by id
    @Transactional
    public TheatreResponse getTheatreById(Long id){
        Theatre theatre=theatreRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Theatre not found"));
        return theatreMapper.toResponse(theatre);
    }

    @Transactional
    public List<TheatreResponse> getAllTheatres() {
        return theatreRepository.findAll()
                .stream()
                .map(theatreMapper::toResponse)
                .toList();
    }

    @Transactional
    public TheatreResponse updateTheatre(Long id ,TheatreRequest request){
        Theatre theatre=theatreRepository.findById(id)
                .orElseThrow(() ->
                        new 	ResourceNotFoundException("Theatre not found"));
        theatre.setName(request.name());
        theatre.setAddress(request.address());
        theatre.setCity(request.city());
        theatre.setState(request.state());
        theatre.setPincode(request.pincode());
        Theatre updatedTheatre=theatreRepository.save(theatre);
        return theatreMapper.toResponse(updatedTheatre);
    }

    @Transactional
    public void deleteTheatre(Long id){
        Theatre theatre=theatreRepository.findById(id)
                .orElseThrow(() ->
                        new 	ResourceNotFoundException("Theatre not found"));
        theatre.setStatus(TheatreStatus.INACTIVE);
        theatreRepository.save(theatre);
    }

    @Transactional
    public List<TheatreResponse> getTheatreByCity(String city) {
        return theatreRepository.findByCityIgnoreCase(city)
                .stream()
                .map(theatreMapper::toResponse)
                .toList();

    }

    @Transactional
    public List<TheatreResponse> searchTheatre(String name){
        return theatreRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(theatreMapper::toResponse)
                .toList();
    }

    @Transactional
    public List<TheatreResponse> getTheatresByStatus(TheatreStatus status){
        return theatreRepository.findByStatus(status)
                .stream()
                .map(theatreMapper::toResponse)
                .toList();
    }

    @Transactional
    public TheatreResponse updateTheatreStatus(Long id, TheatreStatus status){
        Theatre theatre=theatreRepository.findById(id)
                .orElseThrow(() ->
                        new 	ResourceNotFoundException("Theatre not found"));
        theatre.setStatus(status);
        Theatre updatedTheatre = theatreRepository.save(theatre);
        return theatreMapper.toResponse(updatedTheatre);
    }


}
