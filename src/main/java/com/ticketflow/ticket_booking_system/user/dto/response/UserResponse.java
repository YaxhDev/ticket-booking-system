package com.ticketflow.ticket_booking_system.user.dto.response;

import com.ticketflow.ticket_booking_system.user.enums.AccountStatus;
import com.ticketflow.ticket_booking_system.user.enums.UserRole;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        UserRole role,
        AccountStatus status,
        boolean emailVerified,
        LocalDateTime createdAt
) {
}
