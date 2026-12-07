package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.*;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.service.HistoryService;

import org.springframework.data.domain.Page;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/patient")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    // =====================================================
    // APPOINTMENT HISTORY
    // =====================================================

    @GetMapping("/appointments/history")
    public Page<AppointmentHistoryDTO> getAppointments(
            @RequestParam String patientEmail,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        AppointmentStatus appointmentStatus = null;

        if (status != null && !status.isBlank()) {
            appointmentStatus = AppointmentStatus.valueOf(status.toUpperCase());
        }

        return historyService.getAppointmentHistory(
                patientEmail,
                startDate,
                endDate,
                appointmentStatus,
                page,
                size
        );
    }

    // =====================================================
    // PAYMENT HISTORY
    // =====================================================

    @GetMapping("/payments/history")
    public Page<PaymentHistoryDTO> getPayments(
            @RequestParam String patientEmail,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PaymentStatus paymentStatus = null;

        if (status != null && !status.isBlank()) {
            paymentStatus = PaymentStatus.valueOf(status.toUpperCase());
        }

        return historyService.getPaymentHistory(
                patientEmail,
                startDate,
                endDate,
                paymentStatus,
                page,
                size
        );
    }

    // =====================================================
    // PATIENT ANALYTICS
    // =====================================================

    @GetMapping("/analytics")
    public List<PatientAnalyticsDTO> getAnalytics(
            @RequestParam String patientEmail) {
        return historyService.getPatientAnalytics(patientEmail);
    }

    // =====================================================
    // REFUND SUMMARY
    // =====================================================

    @GetMapping("/refund-summary")
    public RefundSummaryDTO getRefundSummary(
            @RequestParam String patientEmail) {
        return historyService.getRefundSummary(patientEmail);
    }

    // =====================================================
    // DOWNLOAD INVOICE
    // =====================================================

    @GetMapping("/payments/{paymentId}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long paymentId) {

        byte[] pdf = historyService.generateInvoice(paymentId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=invoice_" + paymentId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}