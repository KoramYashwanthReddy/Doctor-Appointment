package com.yashwanth.doctor.service;

import com.yashwanth.doctor.entity.Appointment;
import com.yashwanth.doctor.entity.AppointmentStatus;
import com.yashwanth.doctor.entity.Payment;
import com.yashwanth.doctor.entity.PaymentStatus;
import com.yashwanth.doctor.repository.AppointmentRepository;
import com.yashwanth.doctor.repository.PaymentRepository;
import com.yashwanth.doctor.service.payment.PaymentGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PaymentService {

    private final PaymentGateway paymentGateway;
    private final PaymentRepository paymentRepository;
    private final AppointmentRepository appointmentRepository;
    private final EarningsPublisher earningsPublisher;
    private final EmailService emailService;
    private final String razorpayKeyId;

    private final double PLATFORM_PERCENT = 10.0;
    private final double DOCTOR_PERCENT = 80.0;
    private final double HOSPITAL_PERCENT = 10.0;

    private final AtomicLong invoiceCounter = new AtomicLong(1);

    public PaymentService(PaymentGateway paymentGateway,
                          PaymentRepository paymentRepository,
                          AppointmentRepository appointmentRepository,
                          EarningsPublisher earningsPublisher,
                          EmailService emailService,
                          @Value("${razorpay.key}") String razorpayKeyId) {
        this.paymentGateway = paymentGateway;
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
        this.earningsPublisher = earningsPublisher;
        this.emailService = emailService;
        this.razorpayKeyId = razorpayKeyId;
    }

    @Transactional
    public Payment createOrder(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Appointment not eligible for payment");
        }

        Payment existingPayment = paymentRepository.findByAppointment_IdAndStatus(
                appointmentId, PaymentStatus.CREATED).orElse(null);

        if (existingPayment != null) {
            attachCheckoutMetadata(existingPayment);
            return existingPayment;
        }

        appointmentRepository.lockSlot(appointment.getDoctorName(), appointment.getAppointmentTime());

        List<Appointment> existingAppointments =
                appointmentRepository.findByDoctorNameAndAppointmentTime(
                        appointment.getDoctorName(),
                        appointment.getAppointmentTime());

        for (Appointment existing : existingAppointments) {
            if (!existing.getId().equals(appointment.getId())) {
                if (existing.getStatus() == AppointmentStatus.APPROVED ||
                        existing.getStatus() == AppointmentStatus.COMPLETED) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Slot already booked");
                }

                if (existing.getStatus() == AppointmentStatus.PENDING_PAYMENT &&
                        existing.getSlotLockedUntil() != null &&
                        existing.getSlotLockedUntil().isAfter(LocalDateTime.now())) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Slot already locked by another user");
                }
            }
        }

        if (appointment.getSlotLockedUntil() != null &&
                appointment.getSlotLockedUntil().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Slot already locked for payment");
        }

        double total = appointment.getConsultationFee();
        String orderId = paymentGateway.createOrder(total);

        Payment payment = new Payment();
        payment.setRazorpayOrderId(orderId);
        payment.setAmount(total);
        payment.setAmountInPaise(Math.round(total * 100.0d));
        payment.setRazorpayKeyId(razorpayKeyId);
        payment.setPaidAmount(0.0);
        payment.setRemainingAmount(total);
        payment.setPlatformFee(total * PLATFORM_PERCENT / 100);
        payment.setDoctorEarning(total * DOCTOR_PERCENT / 100);
        payment.setHospitalShare(total * HOSPITAL_PERCENT / 100);
        payment.setCurrency("INR");
        payment.setStatus(PaymentStatus.CREATED);
        payment.setAppointment(appointment);
        payment.setCreatedAt(LocalDateTime.now());
        payment.setTotalRefunded(0.0);

        appointment.setStatus(AppointmentStatus.PENDING_PAYMENT);
        appointment.setPaymentInitiatedAt(LocalDateTime.now());
        appointment.setSlotLockedUntil(LocalDateTime.now().plusMinutes(10));

        appointmentRepository.save(appointment);

        Payment savedPayment = paymentRepository.save(payment);
        attachCheckoutMetadata(savedPayment);

        notifySilently(() -> emailService.sendPaymentInitiatedEmail(
                appointment.getPatientEmail(),
                appointment.getPatientEmail(),
                appointment.getDoctorName(),
                appointment.getAppointmentTime(),
                appointment.getConsultationFee()
        ));

        return savedPayment;
    }

    @Transactional
    public void verifyPayment(String orderId, String paymentId, String signature) {
        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));

        if (!paymentGateway.verifyPayment(orderId, paymentId, signature)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid signature");
        }

        completeSuccessfulPayment(payment, paymentId);
    }

    @Transactional
    public void processWebhookPaymentSuccess(String orderId, String paymentId) {
        Payment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        completeSuccessfulPayment(payment, paymentId);
    }

    @Transactional
    public void refundPayment(String paymentId, double amount) {
        Payment payment = paymentRepository.findByRazorpayPaymentId(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        if (amount > payment.getPaidAmount()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Refund exceeds paid amount");
        }

        paymentGateway.refund(paymentId, amount);

        payment.setPaidAmount(payment.getPaidAmount() - amount);
        payment.setTotalRefunded(payment.getTotalRefunded() + amount);

        if (payment.getPaidAmount() == 0) {
            payment.setStatus(PaymentStatus.REFUNDED);
        }

        payment.setUpdatedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        Appointment appointment = payment.getAppointment();
        appointment.setStatus(AppointmentStatus.REFUNDED);
        appointmentRepository.save(appointment);

        notifySilently(() -> emailService.sendRefundEmail(
                appointment.getPatientEmail(),
                appointment.getPatientEmail(),
                appointment.getDoctorName(),
                appointment.getAppointmentTime(),
                amount
        ));
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPatientPayments(String email) {
        return paymentRepository.findByAppointment_PatientEmail(email);
    }

    public List<Payment> getDoctorPayments(String doctorName) {
        return paymentRepository.findByAppointment_DoctorName(doctorName);
    }

    private void completeSuccessfulPayment(Payment payment, String paymentId) {
        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            return;
        }

        if (paymentRepository.existsByRazorpayPaymentId(paymentId)) {
            return;
        }

        Appointment appointment = payment.getAppointment();
        if (appointment.getSlotLockedUntil() == null ||
                appointment.getSlotLockedUntil().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.GONE, "Slot lock expired. Please book again.");
        }

        payment.setRazorpayPaymentId(paymentId);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setPaidAmount(payment.getAmount());
        payment.setRemainingAmount(0.0);
        payment.setUpdatedAt(LocalDateTime.now());
        payment.setInvoiceNumber(generateInvoiceNumber());

        appointment.setStatus(AppointmentStatus.APPROVED);
        appointment.setSlotLockedUntil(null);

        appointmentRepository.save(appointment);
        paymentRepository.save(payment);

        earningsPublisher.pushDoctorEarnings(appointment.getDoctorName(), payment.getDoctorEarning());

        notifySilently(() -> emailService.sendPaymentSuccessEmail(
                appointment.getPatientEmail(),
                appointment.getPatientEmail(),
                appointment.getDoctorName(),
                appointment.getAppointmentTime(),
                payment.getAmount(),
                payment.getInvoiceNumber()
        ));
    }

    private void attachCheckoutMetadata(Payment payment) {
        payment.setRazorpayKeyId(razorpayKeyId);
        payment.setAmountInPaise(Math.round(payment.getAmount() * 100.0d));
    }

    private String generateInvoiceNumber() {
        return "INV-" + Year.now().getValue() + "-" + String.format("%05d", invoiceCounter.getAndIncrement());
    }

    private void notifySilently(NotificationTask task) {
        try {
            task.run();
        } catch (Exception ignored) {
            // Notifications must never block payment processing.
        }
    }

    @FunctionalInterface
    private interface NotificationTask {
        void run() throws Exception;
    }
}
