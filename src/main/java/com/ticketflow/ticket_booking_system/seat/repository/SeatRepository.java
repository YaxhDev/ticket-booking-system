package com.ticketflow.ticket_booking_system.seat.repository;

import com.ticketflow.ticket_booking_system.seat.entity.Seat;
import com.ticketflow.ticket_booking_system.seat.enums.SeatStatus;
import com.ticketflow.ticket_booking_system.seat.enums.SeatType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat,Long> {
    List<Seat> findByScreenId(Long screenId);
    List<Seat> findByScreenIdAndStatus(Long screenId, SeatStatus status);
    List<Seat> findByScreenIdAndSeatType(Long screenId, SeatType seatType);
    List<Seat> findByScreenIdAndRowLabel(Long screenId, String rowLabel);
    boolean existsByScreenIdAndRowLabelAndSeatNumber(Long screenId, String rowLabel, Integer seatNumber);
    long countByScreenId(Long screenId);

    boolean existsByScreenIdAndRowLabelAndSeatNumberAndIdNot(Long screenId, String rowLabel, Integer seatNumber, Long id);
}
