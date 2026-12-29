package com.ticketflow.ticket_booking_system.booking.repository;

import com.ticketflow.ticket_booking_system.booking.entity.Booking;
import com.ticketflow.ticket_booking_system.booking.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.lang.ScopedValue;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking,Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    List<Booking> findByUserId(Long userId);
    List<Booking> findByShowId(Long showId);
    List<Booking> findByStatus(BookingStatus status);
    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);
    List<Booking> findByStatusAndExpiresAtBefore(BookingStatus status, LocalDateTime time);
    boolean existsByBookingReference(String bookingReference);
    boolean existsByShowIdAndStatus(Long id, BookingStatus bookingStatus);
    @Query("SELECT b.id FROM Booking b " +
            "WHERE b.status = :status AND b.expiresAt <= :time " +
            "ORDER BY b.id")
    List<Long> findExpiredBookingIds(
            @Param("status") BookingStatus status,
            @Param("time") LocalDateTime time
    );
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);
}
