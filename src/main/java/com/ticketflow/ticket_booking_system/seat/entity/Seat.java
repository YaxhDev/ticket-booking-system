package com.ticketflow.ticket_booking_system.seat.entity;

import com.ticketflow.ticket_booking_system.common.entity.BaseEntity;
import com.ticketflow.ticket_booking_system.seat.enums.SeatStatus;
import com.ticketflow.ticket_booking_system.seat.enums.SeatType;
import com.ticketflow.ticket_booking_system.theatre.entity.Screen;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"screen_id", "row_label", "seat_number"}
                )
        }
)
public class Seat extends BaseEntity {
    @Column(nullable = false,length = 10)
    private String rowLabel;

    @Column(nullable = false)
    @Positive
    private Integer seatNumber;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private Screen screen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatType seatType=SeatType.REGULAR;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatStatus status=SeatStatus.ACTIVE;
}
