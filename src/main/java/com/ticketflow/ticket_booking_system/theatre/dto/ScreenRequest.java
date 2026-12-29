package com.ticketflow.ticket_booking_system.theatre.dto;

import com.ticketflow.ticket_booking_system.theatre.entity.Theatre;
import com.ticketflow.ticket_booking_system.theatre.enums.ScreenType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ScreenRequest(
        @NotBlank
        @Size(max = 50)
        String name,
        @NotNull
        @Positive
        Long theatreId,
        @NotNull
        ScreenType screenType
) {

}
