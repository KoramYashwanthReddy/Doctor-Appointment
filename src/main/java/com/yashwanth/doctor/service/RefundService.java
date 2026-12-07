package com.yashwanth.doctor.service;

import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.repository.*;
import com.yashwanth.doctor.service.payment.PaymentGateway;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RefundService {

    private final PaymentRepository paymentRepository;
    private final RefundHistoryRepository refundRepository;
    private final AppointmentRepository appointmentRepository;
    private final PaymentGateway paymentGateway;

    public RefundService(PaymentRepository paymentRepository,
                         RefundHistoryRepository refundRepository,
                         AppointmentRepository appointmentRepository,
                         PaymentGateway paymentGateway) {

        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.appointmentRepository = appointmentRepository;
        this.paymentGateway = paymentGateway;
    }

    public void refund(Long paymentId,
                       double amount,
                       String role,
                       boolean force) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND));

        Appointment appointment = payment.getAppointment();

        if (!force) {
            long hours =
                    Duration.between(
                            LocalDateTime.now(),
                            appointment.getAppointmentTime())
                            .toHours();

            if (hours < 24)
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Refund not allowed within 24 hours");
        }

        if (amount > payment.getPaidAmount())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid refund amount");

        paymentGateway.refund(
                payment.getRazorpayPaymentId(),
                amount
        );

        payment.setPaidAmount(payment.getPaidAmount() - amount);
        payment.setTotalRefunded(payment.getTotalRefunded() + amount);

        if (payment.getPaidAmount() == 0)
            payment.setStatus(PaymentStatus.REFUNDED);

        paymentRepository.save(payment);

        // 🔥 UPDATE APPOINTMENT
        appointment.setStatus(AppointmentStatus.REFUNDED);
        appointment.setCancellationReason("REFUND_PROCESSED");
        appointment.setSlotLockedUntil(null);

        appointmentRepository.save(appointment);

        refundRepository.save(new RefundHistory(
                "RFND_" + System.currentTimeMillis(),
                amount,
                role,
                LocalDateTime.now(),
                payment
        ));
    }

    public List<RefundHistory> getRefundHistory(Long paymentId) {
        return refundRepository.findByPayment_Id(paymentId);
    }
}