package com.ticketflow.ticket_booking_system.show.entity;

import com.ticketflow.ticket_booking_system.common.entity.BaseEntity;
import com.ticketflow.ticket_booking_system.movie.entity.Movie;
import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "shows",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"screen_id","start_time"}
                )
        }
)
public class Show extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShowStatus status=ShowStatus.SCHEDULED;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

}
