package com.ticketflow.ticket_booking_system.show.repository;

import com.ticketflow.ticket_booking_system.show.entity.Show;
import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show,Long> {
    List<Show> findByMovieId(Long movieId);
    List<Show> findByScreenId(Long screenId);
    List<Show> findByStatus(ShowStatus status);
    List<Show> findByMovieIdAndStatus(Long movieId, ShowStatus status);
    List<Show> findByScreenIdAndStatus(Long screenId, ShowStatus status);
    List<Show> findByStartTimeBetween(LocalDateTime start, LocalDateTime end);
    boolean existsByScreenIdAndStartTime(Long screenId, LocalDateTime startTime);
    boolean existsByScreenIdAndStartTimeLessThanAndEndTimeGreaterThanAndStatusNot(
            Long screenId,
            LocalDateTime endTime,
            LocalDateTime startTime,
            ShowStatus status
    );
    boolean existsByScreenIdAndStartTimeLessThanAndEndTimeGreaterThanAndStatusNotAndIdNot(@NotNull @Positive Long aLong, @NotNull @Future LocalDateTime localDateTime, @NotNull @Future LocalDateTime localDateTime1, ShowStatus showStatus, Long id);
}
