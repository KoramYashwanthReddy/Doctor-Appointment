package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.BookAppointmentDTO;
import com.yashwanth.doctor.dto.BookingRequestDTO;
import com.yashwanth.doctor.entity.Appointment;
import com.yashwanth.doctor.entity.Payment;
import com.yashwanth.doctor.service.*;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

    private final AppointmentService appointmentService;
    private final PaymentService paymentService;
    private final RefundService refundService;

    public PatientController(AppointmentService appointmentService,
                             PaymentService paymentService,
                             RefundService refundService) {

        this.appointmentService = appointmentService;
        this.paymentService = paymentService;
        this.refundService = refundService;
    }

 // ============================
 // BOOK
 // ============================
 @PostMapping("/book")
 public ResponseEntity<Appointment> book(
         @Valid @RequestBody BookingRequestDTO request) {

     if (request.getPatientEmail() == null || request.getPatientEmail().isBlank()) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Patient email is required"
         );
     }

     if (request.getPatientName() == null || request.getPatientName().isBlank()) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Patient name is required"
         );
     }

     if (request.getDoctorName() == null || request.getDoctorName().isBlank()) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Doctor name is required"
         );
     }

     if (request.getAppointmentTime() == null) {
         throw new ResponseStatusException(
                 HttpStatus.BAD_REQUEST,
                 "Appointment time is required"
         );
     }

     Appointment appointment = appointmentService.bookAppointment(
             request.getPatientEmail(),
             request.getDoctorName(),
             request.getAppointmentTime(),
             request.getPatientName()
     );

     return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
 }

    // ============================
    // CANCEL
    // ============================
    @PostMapping("/cancel/{id}")
    public ResponseEntity<Appointment> cancel(
            @PathVariable Long id,
            @RequestParam String email) {

        return ResponseEntity.ok(
                appointmentService.cancelAppointment(id, email)
        );
    }

    // ============================
    // PATIENT REFUND
    // ============================
    @PostMapping("/refund/{paymentId}")
    public ResponseEntity<String> refund(
            @PathVariable Long paymentId,
            @RequestParam double amount) throws Exception {

        refundService.refund(paymentId, amount, "PATIENT", false);
        return ResponseEntity.ok("Refund requested");
    }

    // ============================
    // PAYMENT HISTORY
    // ============================
    @GetMapping("/payments")
    public ResponseEntity<List<Payment>> patientPayments(
            @RequestParam String email) {

        return ResponseEntity.ok(
                paymentService.getPatientPayments(email)
        );
    }
}