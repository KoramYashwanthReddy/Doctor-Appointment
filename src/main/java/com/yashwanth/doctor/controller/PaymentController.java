package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.PaymentVerifyRequest;
import com.yashwanth.doctor.dto.RefundRequest;
import com.yashwanth.doctor.entity.Payment;
import com.yashwanth.doctor.service.PaymentService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // =========================================
    // CREATE ORDER
    // =========================================
    @PostMapping("/create/{appointmentId}")
    public ResponseEntity<Payment> createOrder(
            @PathVariable Long appointmentId) {

        return ResponseEntity.ok(
                paymentService.createOrder(appointmentId));
    }

    // =========================================
    // VERIFY PAYMENT (JSON)
    // =========================================
    @PostMapping("/verify")
    public ResponseEntity<String> verify(
            @RequestBody PaymentVerifyRequest request) {

        paymentService.verifyPayment(
                request.getOrderId(),
                request.getPaymentId(),
                request.getSignature()
        );

        return ResponseEntity.ok("Payment verified successfully");
    }

    // =========================================
    // REFUND (JSON)
    // =========================================
    @PostMapping("/refund")
    public ResponseEntity<String> refund(
            @RequestBody RefundRequest request) {

        paymentService.refundPayment(
                request.getPaymentId(),
                request.getAmount()
        );

        return ResponseEntity.ok("Refund successful");
    }
}