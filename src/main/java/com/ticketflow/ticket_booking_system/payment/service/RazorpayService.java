package com.ticketflow.ticket_booking_system.payment.service;

import com.razorpay.Order;
import com.razorpay.Payment;
import com.razorpay.Refund;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.ticketflow.ticket_booking_system.common.exceptions.BadRequestException;
import com.ticketflow.ticket_booking_system.common.exceptions.PaymentGatewayException;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RazorpayService {

    private final RazorpayClient razorpayClient;

    @Value("${razorpay.key.secret}")
    private String keySecret;


    // 1. Create Order

    public String createOrder(BigDecimal amount, String receipt) {

        if (receipt == null || receipt.isBlank() || receipt.length() > 40) {
            throw new BadRequestException("Invalid receipt");
        }
        long amountInPaise = convertToPaise(amount);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", receipt);

        try {
            Order order = razorpayClient.orders.create(orderRequest);
            return order.get("id");
        }
        catch (RazorpayException ex){
            throw new PaymentGatewayException("Failed to create Razorpay order", ex);
        }

    }


    // 2. Verify Payment Signature

    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature
    ) {
        if (orderId == null || orderId.isBlank()) {
            throw new BadRequestException("Order ID is required");
        }
        if (paymentId == null || paymentId.isBlank()) {
            throw new BadRequestException("Payment ID is required");
        }
        if (signature == null || signature.isBlank()) {
            throw new BadRequestException("Payment signature is required");
        }
        JSONObject attributes = new JSONObject();
        attributes.put("razorpay_order_id", orderId);
        attributes.put("razorpay_payment_id", paymentId);
        attributes.put("razorpay_signature", signature);
        try {
            return Utils.verifyPaymentSignature(attributes, keySecret);
        } catch (RazorpayException ex) {
            throw new IllegalStateException("Failed to verify payment signature", ex);
        }
    }


    // 3. Fetch Payment

    public Payment fetchPayment(String paymentId) {
        try {
            return razorpayClient.payments.fetch(paymentId);
        }
        catch (RazorpayException ex){
            throw new PaymentGatewayException("Failed to fetch Razorpay payment", ex);
        }
    }


    // 4. Refund Payment

    public Refund refundPayment(String paymentId, BigDecimal amount) {
        long amountInPaise = convertToPaise(amount);
        JSONObject refundRequest = new JSONObject();
        refundRequest.put("amount", amountInPaise);
        refundRequest.put("speed", "normal");
        try {
            return razorpayClient.payments.refund(paymentId, refundRequest);
        }
        catch (RazorpayException ex){
            throw new PaymentGatewayException("Failed to initiate Razorpay refund", ex);
        }

    }


    // 5. Convert Rupees Into Paise

    private long convertToPaise(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new BadRequestException("Amount must be positive");
        }
        try {
            return amount.movePointRight(2).longValueExact();
        } catch (ArithmeticException ex) {
            throw new BadRequestException("Invalid payment amount");
        }
    }

    //fetch found refund ki detail reterive krna
    public Refund fetchRefund(String paymentId,String refundId){
        try {
            return razorpayClient.payments.fetchRefund(paymentId,refundId);
        }
        catch (RazorpayException ex){
            throw new PaymentGatewayException("failed to fetch refund",ex);
        }
    }


    public List<Refund> fetchAllRefunds(String paymentId){
        try {
            return razorpayClient.payments.fetchAllRefunds(paymentId);
        }
        catch (RazorpayException ex){
            throw  new PaymentGatewayException("failed to fetch payment refund ",ex);
        }
    }


}