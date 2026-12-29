package com.ticketflow.ticket_booking_system.payment.controller;

import com.ticketflow.ticket_booking_system.payment.dto.PaymentRequest;
import com.ticketflow.ticket_booking_system.payment.dto.PaymentResponse;
import com.ticketflow.ticket_booking_system.payment.dto.PaymentVerificationRequest;
import com.ticketflow.ticket_booking_system.payment.enums.PaymentStatus;
import com.ticketflow.ticket_booking_system.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;


    // 1. Create Payment

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @RequestParam Long userId,
            @Valid @RequestBody PaymentRequest request) {

        PaymentResponse response =
                paymentService.createPayment(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    // 2. Verify Payment

    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @RequestParam Long userId,
            @Valid @RequestBody PaymentVerificationRequest request) {

        PaymentResponse response =
                paymentService.verifyPayment(userId, request);

        return ResponseEntity.ok(response);
    }


    // 3. Refund Payment

    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable Long id,
            @RequestParam Long userId) {

        PaymentResponse response =
                paymentService.refundPayment(userId, id);

        return ResponseEntity.ok(response);
    }


    // 4. Refresh Refund Status

    @PostMapping("/{id}/refund/refresh")
    public ResponseEntity<PaymentResponse> refreshRefundStatus(
            @PathVariable Long id,
            @RequestParam Long userId) {

        PaymentResponse response =
                paymentService.refreshRefundStatus(userId, id);

        return ResponseEntity.ok(response);
    }


    // 5. Get Payment By ID

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPaymentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(id));
    }


    // 6. Get All Payments

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {

        return ResponseEntity.ok(
                paymentService.getAllPayments());
    }


    // 7. Get Payments By Booking ID

    @GetMapping("/booking/{bookingId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByBookingId(
            @PathVariable Long bookingId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByBookingId(bookingId));
    }


    // 8. Get Payments By Status

    @GetMapping("/status")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByStatus(
            @RequestParam PaymentStatus status) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByStatus(status));
    }


    // 9. Get Payment By Gateway Order ID

    @GetMapping("/gateway-order/{gatewayOrderId}")
    public ResponseEntity<PaymentResponse> getPaymentByGatewayOrderId(
            @PathVariable String gatewayOrderId) {

        return ResponseEntity.ok(
                paymentService.getPaymentByGatewayOrderId(gatewayOrderId));
    }


    // 10. Get Payment By Gateway Payment ID

    @GetMapping("/gateway-payment/{gatewayPaymentId}")
    public ResponseEntity<PaymentResponse> getPaymentByGatewayPaymentId(
            @PathVariable String gatewayPaymentId) {

        return ResponseEntity.ok(
                paymentService.getPaymentByGatewayPaymentId(gatewayPaymentId));
    }


    // 11. Get Payments By Booking ID And Status

    @GetMapping("/booking/{bookingId}/status")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByBookingIdAndStatus(
            @PathVariable Long bookingId,
            @RequestParam PaymentStatus status) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByBookingIdAndStatus(bookingId, status));
    }
}