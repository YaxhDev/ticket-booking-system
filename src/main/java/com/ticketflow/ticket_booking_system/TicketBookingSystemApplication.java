package com.ticketflow.ticket_booking_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableAsync//Ab email background thread mein send hogi aur payment API ko email delivery ka wait nahi karna padega.
@EnableScheduling//Spring Boot mein scheduled tasks ko enable karta hai, jisse methods automatically fixed intervals par execute ho sakte hain
public class TicketBookingSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(TicketBookingSystemApplication.class, args);
	}

}
