package com.ticketflow.ticket_booking_system.booking.scheduler;

import com.ticketflow.ticket_booking_system.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BookingExpiryScheduler {
    private final BookingService bookingService;

    @Scheduled(fixedDelay = 30000)
    public void expireBookings(){
        bookingService.expirePendingBookings();
    }
}
