package com.ticketflow.ticket_booking_system.payment.repository;

import com.ticketflow.ticket_booking_system.payment.entity.Payment;
import com.ticketflow.ticket_booking_system.payment.enums.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBookingId(Long bookingId);
    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);
    Optional<Payment> findByGatewayPaymentId(String gatewayPaymentId);
    List<Payment> findByStatus(PaymentStatus status);
    List<Payment> findByBookingIdAndStatus(Long bookingId, PaymentStatus status);
    boolean existsByBookingIdAndStatus(Long bookingId, PaymentStatus status);
    @Query("SELECT p.booking.id FROM Payment p WHERE p.id = :paymentId")
    Optional<Long> findBookingIdByPaymentId(@Param("paymentId") Long paymentId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Payment p WHERE p.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") Long id);
    boolean existsByBookingId(Long bookingId);
}