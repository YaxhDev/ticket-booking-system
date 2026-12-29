package com.ticketflow.ticket_booking_system.theatre.repository;

import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScreenRepository extends JpaRepository<Screen, Long> {

    List<Screen> findByTheatreId(Long theatreId);

    List<Screen> findByScreenType(ScreenType screenType);

    List<Screen> findByStatus(ScreenStatus status);

    boolean existsByTheatreIdAndName(Long theatreId, String name);

    List<Screen> findByTheatreIdAndStatus(Long theatreId, ScreenStatus status);

    boolean existsByTheatreIdAndNameAndIdNot(
            Long theatreId, String name, Long id);
}