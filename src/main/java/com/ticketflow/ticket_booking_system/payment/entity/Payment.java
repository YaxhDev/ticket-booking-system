package com.ticketflow.ticket_booking_system.payment.entity;

import com.ticketflow.ticket_booking_system.booking.entity.Booking;
import com.ticketflow.ticket_booking_system.common.entity.BaseEntity;
import com.ticketflow.ticket_booking_system.payment.enums.PaymentMethod;
import com.ticketflow.ticket_booking_system.payment.enums.PaymentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "payments")
public class Payment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "booking_id",nullable = false)
    private Booking booking;

    @Column(nullable = false,precision = 10,scale = 2)
    @Positive
    private BigDecimal amount;

    @Column(nullable = false,length = 3)
    private String currency="INR";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status=PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PaymentMethod paymentMethod;

    @Column(nullable = true,length = 100,unique = true)
    private String gatewayOrderId;

    @Column(nullable = true,length = 100,unique = true)
    private String gatewayPaymentId;

    @Column(nullable = true)
    private LocalDateTime paidAt;

    @Column(nullable = true,length = 500)
    private String failureReason;

    @Column(unique=true,length =100)
    private String gatewayRefundId;





}
