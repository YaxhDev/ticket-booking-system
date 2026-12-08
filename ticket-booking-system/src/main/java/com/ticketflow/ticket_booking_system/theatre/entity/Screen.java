package com.ticketflow.ticket_booking_system.theatre.entity;

import com.ticketflow.ticket_booking_system.common.entity.BaseEntity;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenStatus;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "screens",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"theatre_id", "name"}
                )
        }
)
public class Screen<Theatre> extends BaseEntity {
    @Column(nullable = false,length = 50)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY,optional = false)//Multiple screens ek theatre se belong karti hain
    @JoinColumn(name = "theatre_id",nullable = false)
    private Theatre theatre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScreenType screenType=ScreenType.STANDARD;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScreenStatus status=ScreenStatus.ACTIVE;
}
