package com.ticketflow.ticket_booking_system.show.repository;

import com.ticketflow.ticket_booking_system.show.entity.ShowSeat;
import com.ticketflow.ticket_booking_system.show.enums.ShowSeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.lang.ScopedValue;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {

    List<ShowSeat> findByShowId(Long showId);

    List<ShowSeat> findByShowIdAndStatus(
            Long showId, ShowSeatStatus status);

    Optional<ShowSeat> findByShowIdAndSeatId(
            Long showId, Long seatId);

    boolean existsByShowIdAndSeatId(
            Long showId, Long seatId);

    long countByShowId(Long showId);

    long countByShowIdAndStatus(
            Long showId, ShowSeatStatus status);

    List<ShowSeat> findByStatusAndLockedUntilBefore(
            ShowSeatStatus status, LocalDateTime time);

    List<ShowSeat> id(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ShowSeat s WHERE s.id = :id")
    Optional<ShowSeat> findByIdForUpdate(@Param("id") Long id);
}