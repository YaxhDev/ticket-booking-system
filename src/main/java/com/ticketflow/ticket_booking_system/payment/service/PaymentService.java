package com.ticketflow.ticket_booking_system.payment.service;

import com.razorpay.Refund;
import com.ticketflow.ticket_booking_system.booking.entity.Booking;
import com.ticketflow.ticket_booking_system.booking.enums.BookingStatus;
import com.ticketflow.ticket_booking_system.booking.repository.BookingRepository;
import com.ticketflow.ticket_booking_system.booking.repository.BookingSeatRepository;
import com.ticketflow.ticket_booking_system.common.exceptions.BadRequestException;
import com.ticketflow.ticket_booking_system.common.exceptions.ConflictException;
import com.ticketflow.ticket_booking_system.common.exceptions.ForbiddenException;
import com.ticketflow.ticket_booking_system.common.exceptions.ResourceNotFoundException;
import com.ticketflow.ticket_booking_system.notification.event.BookingConfirmedEvent;
import com.ticketflow.ticket_booking_system.payment.dto.PaymentRequest;
import com.ticketflow.ticket_booking_system.payment.dto.PaymentResponse;
import com.ticketflow.ticket_booking_system.payment.dto.PaymentVerificationRequest;
import com.ticketflow.ticket_booking_system.payment.entity.Payment;
import com.ticketflow.ticket_booking_system.payment.enums.PaymentStatus;
import com.ticketflow.ticket_booking_system.payment.mapper.PaymentMapper;
import com.ticketflow.ticket_booking_system.payment.repository.PaymentRepository;
import com.ticketflow.ticket_booking_system.show.entity.ShowSeat;
import com.ticketflow.ticket_booking_system.show.enums.ShowSeatStatus;
import com.ticketflow.ticket_booking_system.show.enums.ShowStatus;
import com.ticketflow.ticket_booking_system.show.repository.ShowSeatRepository;
import com.ticketflow.ticket_booking_system.user.enums.AccountStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final PaymentMapper paymentMapper;
    private final RazorpayService razorpayService;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final PlatformTransactionManager transactionManager;
    private final ApplicationEventPublisher eventPublisher;


    // 1. Create Payment

    @Transactional
    public PaymentResponse createPayment(Long userId, PaymentRequest request) {

        Booking booking = bookingRepository
                .findByIdForUpdate(request.bookingId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException(
                    "Booking does not belong to this user");
        }

        if (booking.getUser().getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException("User account is not active");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ConflictException("Booking is not pending");
        }

        LocalDateTime now = LocalDateTime.now();

        if (!booking.getExpiresAt().isAfter(now)) {
            throw new ConflictException("Booking has expired");
        }

        if (booking.getShow().getStatus() != ShowStatus.SCHEDULED
                || !booking.getShow().getStartTime().isAfter(now)) {
            throw new ConflictException("Show is not available for payment");
        }

        if (paymentRepository.existsByBookingId(booking.getId())) {
            throw new ConflictException("Payment already exists for this booking");
        }

        String receipt = "pay_" + UUID.randomUUID();

        String gatewayOrderId = razorpayService.createOrder(
                booking.getTotalAmount(), receipt);

        Payment payment = paymentMapper.toEntity(booking);

        payment.setGatewayOrderId(gatewayOrderId);
        payment.setStatus(PaymentStatus.PENDING);

        Payment savedPayment = paymentRepository.save(payment);

        return paymentMapper.toResponse(savedPayment);
    }


    // 2. Verify Payment

    @Transactional
    public PaymentResponse verifyPayment(
            Long userId, PaymentVerificationRequest request) {

        LockedPayment lockedPayment =
                lockOwnedPayment(userId, request.paymentId());

        Booking booking = lockedPayment.booking();
        Payment payment = lockedPayment.payment();

        String orderId = payment.getGatewayOrderId();

        if (orderId == null || orderId.isBlank()) {
            throw new ConflictException("Gateway order not created");
        }

        if (!orderId.equals(request.gatewayOrderId())) {
            throw new BadRequestException("Invalid gateway order ID");
        }

        boolean signatureValid = razorpayService.verifyPaymentSignature(
                orderId,
                request.gatewayPaymentId(),
                request.signature()
        );

        if (!signatureValid) {
            throw new BadRequestException("Invalid payment signature");
        }

        // Prevent duplicate processing

        if (payment.getStatus() == PaymentStatus.SUCCESS
                || payment.getStatus() == PaymentStatus.REFUND_REQUIRED
                || payment.getStatus() == PaymentStatus.REFUND_PENDING
                || payment.getStatus() == PaymentStatus.REFUNDED) {

            if (!request.gatewayPaymentId()
                    .equals(payment.getGatewayPaymentId())) {
                throw new ConflictException("Payment already processed");
            }

            return paymentMapper.toResponse(payment);
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ConflictException("Payment is not pending");
        }

        // Fetch actual payment from Razorpay

        com.razorpay.Payment razorpayPayment =
                razorpayService.fetchPayment(request.gatewayPaymentId());

        if (!request.gatewayPaymentId().equals(razorpayPayment.get("id"))) {
            throw new BadRequestException("Payment ID mismatch");
        }

        if (!orderId.equals(razorpayPayment.get("order_id"))) {
            throw new BadRequestException("Payment order mismatch");
        }

        if (!"captured".equals(razorpayPayment.get("status"))) {
            throw new ConflictException("Payment is not captured");
        }

        if (!payment.getCurrency().equals(razorpayPayment.get("currency"))) {
            throw new BadRequestException("Currency mismatch");
        }

        // Verify payment amount

        Number gatewayAmount = razorpayPayment.get("amount");

        if (!matchesAmount(payment.getAmount(), gatewayAmount)
                || payment.getAmount()
                .compareTo(booking.getTotalAmount()) != 0) {
            throw new BadRequestException("Payment amount mismatch");
        }

        Number refundedAmount = razorpayPayment.get("amount_refunded");

        if (refundedAmount == null || refundedAmount.longValue() != 0) {
            throw new ConflictException("Payment already refunded or unavailable");
        }

        // Store gateway payment details

        payment.setGatewayPaymentId(request.gatewayPaymentId());
        payment.setPaidAt(LocalDateTime.now());

        LocalDateTime now = LocalDateTime.now();

        // Check booking availability

        if (booking.getStatus() != BookingStatus.PENDING
                || !booking.getExpiresAt().isAfter(now)
                || booking.getShow().getStatus() != ShowStatus.SCHEDULED
                || !booking.getShow().getStartTime().isAfter(now)) {

            return markRefundRequired(
                    payment, "Booking is no longer available");
        }

        // Retrieve booking seats

        List<Long> seatIds = bookingSeatRepository
                .findByBookingId(booking.getId())
                .stream()
                .map(bookingSeat -> bookingSeat.getShowSeat().getId())
                .sorted()
                .toList();

        List<ShowSeat> showSeats = new ArrayList<>();

        boolean seatsValid = !seatIds.isEmpty();

        // Lock and validate seats

        for (Long seatId : seatIds) {

            ShowSeat showSeat = showSeatRepository
                    .findByIdForUpdate(seatId)
                    .orElse(null);

            if (showSeat == null) {
                seatsValid = false;
                break;
            }

            if (showSeat.getStatus() != ShowSeatStatus.LOCKED
                    || !showSeat.getShow().getId()
                    .equals(booking.getShow().getId())
                    || !Objects.equals(
                    showSeat.getLockedUntil(),
                    booking.getExpiresAt())) {

                seatsValid = false;
            }

            showSeats.add(showSeat);
        }

        now = LocalDateTime.now();

        if (!seatsValid
                || !booking.getExpiresAt().isAfter(now)
                || booking.getShow().getStatus() != ShowStatus.SCHEDULED
                || !booking.getShow().getStartTime().isAfter(now)) {

            return markRefundRequired(
                    payment, "Seat reservation is no longer valid");
        }

        // Update seat status

        for (ShowSeat showSeat : showSeats) {
            showSeat.setStatus(ShowSeatStatus.BOOKED);
            showSeat.setLockedUntil(null);
        }

        showSeatRepository.saveAll(showSeats);

        // Confirm booking

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);

        // Update payment status

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setFailureReason(null);

        Payment savedPayment = paymentRepository.save(payment);

        // Generate seat labels for email

        List<String> seatLabels = showSeats.stream()
                .map(showSeat ->
                        showSeat.getSeat().getRowLabel()
                                + showSeat.getSeat().getSeatNumber())
                .toList();

        // Create booking confirmation event

        BookingConfirmedEvent event = new BookingConfirmedEvent(
                booking.getUser().getEmail(),
                booking.getUser().getFirstName(),
                booking.getBookingReference(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getScreen().getTheatre().getName(),
                booking.getShow().getScreen().getName(),
                booking.getShow().getStartTime(),
                seatLabels,
                booking.getTotalAmount()
        );

        // Publish booking confirmation event

        eventPublisher.publishEvent(event);

        return paymentMapper.toResponse(savedPayment);
    }


    // 3. Refund Payment

    public PaymentResponse refundPayment(Long userId, Long paymentId) {

        RefundCommand command = prepareRefund(userId, paymentId);

        com.razorpay.Payment gatewayPayment =
                razorpayService.fetchPayment(command.gatewayPaymentId());

        Number gatewayAmount = gatewayPayment.get("amount");

        if (!command.gatewayPaymentId().equals(gatewayPayment.get("id"))
                || !"INR".equals(gatewayPayment.get("currency"))
                || !matchesAmount(command.amount(), gatewayAmount)) {

            throw new ConflictException("Gateway payment details mismatch");
        }

        // Check existing refunds

        List<Refund> existingRefunds =
                razorpayService.fetchAllRefunds(command.gatewayPaymentId());

        if (!existingRefunds.isEmpty()) {

            if (existingRefunds.size() != 1) {
                throw new ConflictException(
                        "Multiple refunds require reconciliation");
            }

            return saveRefundResult(
                    userId, paymentId, existingRefunds.get(0));
        }

        // Check payment capture

        if (!"captured".equals(gatewayPayment.get("status"))) {
            throw new ConflictException("Payment is not captured");
        }

        Number refundedAmount = gatewayPayment.get("amount_refunded");

        if (refundedAmount == null || refundedAmount.longValue() != 0) {
            throw new ConflictException(
                    "Existing refund requires reconciliation");
        }

        // Initiate refund

        Refund refund = razorpayService.refundPayment(
                command.gatewayPaymentId(),
                command.amount()
        );

        return saveRefundResult(userId, paymentId, refund);
    }


    // 4. Refresh Refund Status

    public PaymentResponse refreshRefundStatus(
            Long userId, Long paymentId) {

        TransactionTemplate transaction = newTransaction(true);

        PaymentResponse currentPayment = transaction.execute(status -> {

            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Payment not found"));

            if (!payment.getBooking().getUser().getId().equals(userId)) {
                throw new ForbiddenException(
                        "Payment does not belong to this user");
            }

            return paymentMapper.toResponse(payment);
        });

        if (currentPayment.status() == PaymentStatus.REFUNDED) {
            return currentPayment;
        }

        if (currentPayment.status() != PaymentStatus.REFUND_PENDING) {
            throw new ConflictException("Refund is not pending");
        }

        String gatewayPaymentId = currentPayment.gatewayPaymentId();
        String gatewayRefundId = currentPayment.gatewayRefundId();

        if (gatewayPaymentId == null || gatewayPaymentId.isBlank()) {
            throw new ConflictException("Gateway payment ID not found");
        }

        Refund refund;

        if (gatewayRefundId != null && !gatewayRefundId.isBlank()) {

            refund = razorpayService.fetchRefund(
                    gatewayPaymentId, gatewayRefundId);

        } else {

            List<Refund> refunds =
                    razorpayService.fetchAllRefunds(gatewayPaymentId);

            if (refunds.isEmpty()) {
                return currentPayment;
            }

            if (refunds.size() != 1) {
                throw new ConflictException(
                        "Multiple refunds require reconciliation");
            }

            refund = refunds.get(0);
        }

        return saveRefundResult(userId, paymentId, refund);
    }


    // 5. Get Payment By ID

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentById(Long id) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return paymentMapper.toResponse(payment);
    }


    // 6. Get All Payments

    @Transactional(readOnly = true)
    public List<PaymentResponse> getAllPayments() {

        return paymentRepository.findAll()
                .stream()
                .map(paymentMapper::toResponse)
                .toList();
    }


    // 7. Get Payments By Booking ID

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByBookingId(Long bookingId) {

        return paymentRepository.findByBookingId(bookingId)
                .stream()
                .map(paymentMapper::toResponse)
                .toList();
    }


    // 8. Get Payments By Status

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByStatus(PaymentStatus status) {

        return paymentRepository.findByStatus(status)
                .stream()
                .map(paymentMapper::toResponse)
                .toList();
    }


    // 9. Get Payment By Gateway Order ID

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByGatewayOrderId(String gatewayOrderId) {

        Payment payment = paymentRepository
                .findByGatewayOrderId(gatewayOrderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return paymentMapper.toResponse(payment);
    }


    // 10. Get Payment By Gateway Payment ID

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByGatewayPaymentId(
            String gatewayPaymentId) {

        Payment payment = paymentRepository
                .findByGatewayPaymentId(gatewayPaymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return paymentMapper.toResponse(payment);
    }


    // 11. Get Payments By Booking ID And Status

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentsByBookingIdAndStatus(
            Long bookingId, PaymentStatus status) {

        return paymentRepository
                .findByBookingIdAndStatus(bookingId, status)
                .stream()
                .map(paymentMapper::toResponse)
                .toList();
    }


    // Helper 1: Lock Booking And Payment

    private LockedPayment lockOwnedPayment(
            Long userId, Long paymentId) {

        Long bookingId = paymentRepository
                .findBookingIdByPaymentId(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        Payment payment = paymentRepository
                .findByIdForUpdate(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        if (!payment.getBooking().getId().equals(booking.getId())) {
            throw new ConflictException("Payment booking mismatch");
        }

        if (!booking.getUser().getId().equals(userId)) {
            throw new ForbiddenException(
                    "Booking does not belong to this user");
        }

        return new LockedPayment(booking, payment);
    }


    // Helper 2: Prepare Refund

    private RefundCommand prepareRefund(Long userId, Long paymentId) {

        TransactionTemplate transaction = newTransaction(false);

        return transaction.execute(status -> {

            LockedPayment lockedPayment =
                    lockOwnedPayment(userId, paymentId);

            Payment payment = lockedPayment.payment();

            if (payment.getStatus() != PaymentStatus.REFUND_REQUIRED) {
                throw new ConflictException(
                        "Payment is not eligible for refund initiation");
            }

            if (payment.getGatewayPaymentId() == null
                    || payment.getGatewayPaymentId().isBlank()) {
                throw new ConflictException("Gateway payment ID not found");
            }

            payment.setStatus(PaymentStatus.REFUND_PENDING);

            paymentRepository.save(payment);

            return new RefundCommand(
                    payment.getGatewayPaymentId(),
                    payment.getAmount()
            );
        });
    }


    // Helper 3: Save Refund Result

    private PaymentResponse saveRefundResult(
            Long userId, Long paymentId, Refund refund) {

        TransactionTemplate transaction = newTransaction(false);

        return transaction.execute(status -> {

            LockedPayment lockedPayment =
                    lockOwnedPayment(userId, paymentId);

            Payment payment = lockedPayment.payment();

            String refundId = refund.get("id");
            String refundStatus = refund.get("status");
            Number refundAmount = refund.get("amount");

            if (refundId == null || refundId.isBlank()
                    || !Objects.equals(
                    payment.getGatewayPaymentId(),
                    refund.get("payment_id"))
                    || !payment.getCurrency().equals(refund.get("currency"))
                    || !matchesAmount(payment.getAmount(), refundAmount)) {

                throw new ConflictException("Refund details mismatch");
            }

            if (payment.getGatewayRefundId() != null
                    && !payment.getGatewayRefundId().equals(refundId)) {

                throw new ConflictException("Refund ID mismatch");
            }

            if (payment.getStatus() == PaymentStatus.REFUNDED) {
                return paymentMapper.toResponse(payment);
            }

            if (payment.getStatus() != PaymentStatus.REFUND_PENDING) {
                throw new ConflictException("Refund is not pending");
            }

            payment.setGatewayRefundId(refundId);

            if ("processed".equals(refundStatus)) {

                payment.setStatus(PaymentStatus.REFUNDED);
                payment.setFailureReason(null);

            } else if ("pending".equals(refundStatus)) {

                payment.setStatus(PaymentStatus.REFUND_PENDING);

            } else {

                payment.setStatus(PaymentStatus.REFUND_PENDING);
                payment.setFailureReason(
                        "Refund requires reconciliation");
            }

            Payment savedPayment = paymentRepository.save(payment);

            return paymentMapper.toResponse(savedPayment);
        });
    }


    // Helper 4: Mark Refund Required

    private PaymentResponse markRefundRequired(
            Payment payment, String reason) {

        payment.setStatus(PaymentStatus.REFUND_REQUIRED);
        payment.setFailureReason(reason);

        return paymentMapper.toResponse(
                paymentRepository.save(payment));
    }


    // Helper 5: Match Payment Amount

    private boolean matchesAmount(
            BigDecimal amount, Number gatewayAmount) {

        if (amount == null || gatewayAmount == null) {
            return false;
        }

        BigDecimal expectedAmount = amount.movePointRight(2);

        return expectedAmount.compareTo(
                new BigDecimal(gatewayAmount.toString())) == 0;
    }


    // Helper 6: Create New Transaction

    private TransactionTemplate newTransaction(boolean readOnly) {

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        transaction.setReadOnly(readOnly);

        transaction.setPropagationBehavior(
                TransactionDefinition.PROPAGATION_REQUIRES_NEW);

        return transaction;
    }


    // Internal Records

    private record LockedPayment(
            Booking booking,
            Payment payment
    ) {
    }

    private record RefundCommand(
            String gatewayPaymentId,
            BigDecimal amount
    ) {
    }
}