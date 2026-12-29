package com.ticketflow.ticket_booking_system.common.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String,String> fieldErrors
) {
}
