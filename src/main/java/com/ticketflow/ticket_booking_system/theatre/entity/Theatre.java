package com.ticketflow.ticket_booking_system.theatre.entity;

import com.ticketflow.ticket_booking_system.common.entity.BaseEntity;
import com.ticketflow.ticket_booking_system.theatre.enums.TheatreStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "theatres")
public class Theatre extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 500)
    private String address;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Pattern(regexp = "^[1-9][0-9]{5}$")
    @Column(nullable = false, length = 6)
    private String pincode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TheatreStatus status = TheatreStatus.ACTIVE;
}