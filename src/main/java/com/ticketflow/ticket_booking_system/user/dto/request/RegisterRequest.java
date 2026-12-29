package com.ticketflow.ticket_booking_system.user.dto.request;

import jakarta.validation.constraints.*;

public record RegisterRequest (
        @NotBlank
        @Size(max = 50)
        String firstName,
        @NotBlank
        @Size(max = 50)
        String lastName,
        @NotBlank
        @Email
        @Size(max = 150)
        String email,
        @NotBlank
        @Size(min = 8)
        String password,
        @NotBlank
        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Invalid mobile number"
        )
        String phoneNumber

){
}
