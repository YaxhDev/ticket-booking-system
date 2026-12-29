package com.ticketflow.ticket_booking_system.movie.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record MovieRequest(

        //Input ayega json format m
        @NotBlank
        @Size(max = 150)
        String title,

        @Size(max = 2000)
        String description,

        @NotNull
        @Positive
        Integer durationMinutes,

        @NotBlank
        @Size(max = 50)
        String language,

        @NotBlank
        @Size(max = 100)
        String genre,

        @NotNull
        LocalDate releaseDate,

        @Size(max = 1000)
        String posterUrl,

        @Size(max = 10)
        String certificate

) {
}