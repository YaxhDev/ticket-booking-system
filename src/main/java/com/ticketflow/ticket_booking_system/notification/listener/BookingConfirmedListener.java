package com.ticketflow.ticket_booking_system.notification.listener;

import com.ticketflow.ticket_booking_system.notification.event.BookingConfirmedEvent;
import com.ticketflow.ticket_booking_system.notification.service.EmailService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Transaction;
import org.springframework.mail.MailException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class BookingConfirmedListener {
    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleBookingConfirmed(BookingConfirmedEvent event){
        String subject="TicketFlow - Booking Confirmed";
        String body = """
        Dear %s,

        Your booking has been confirmed!

        Movie: %s
        Theatre: %s
        Screen: %s
        Show Time: %s
        Seats: %s
        Total Amount: %s
        Booking Reference: %s

        Team TicketFlow
        """.formatted(
                // Yahan event se values pass karo
                event.firstName(),
                event.movieTitle(),
                event.theatreName(),
                event.screenName(),
                event.startTime(),
                String.join(", ", event.seats()),
                event.totalAmount(),
                event.bookingReference()
        );

        try {
            emailService.sendMail(event.email(), subject,body);
        }
        catch (MailException ex){
            log.error("Failed to send booking confirmation email",ex);
        }

    }
}
