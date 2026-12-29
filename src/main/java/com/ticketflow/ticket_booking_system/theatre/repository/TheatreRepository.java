package com.ticketflow.ticket_booking_system.theatre.repository;

import com.ticketflow.ticket_booking_system.theatre.entity.Theatre;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TheatreRepository extends JpaRepository<Theatre, Long> {
    List<Theatre> findByCityIgnoreCase(String city);
    List<Theatre> findByStateIgnoreCase(String state);
    List<Theatre> findByPincode(String pincode);
    List<Theatre> findByNameContainingIgnoreCase(String name);
    List<Theatre> findByStatus(TheatreStatus status);
}