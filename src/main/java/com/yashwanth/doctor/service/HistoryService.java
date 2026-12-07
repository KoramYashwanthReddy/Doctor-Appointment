package com.yashwanth.doctor.service;

import com.yashwanth.doctor.dto.*;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.repository.*;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class HistoryService {

    private final AppointmentRepository appointmentRepository;
    private final PaymentRepository paymentRepository;

    public HistoryService(AppointmentRepository appointmentRepository,
                          PaymentRepository paymentRepository) {
        this.appointmentRepository = appointmentRepository;
        this.paymentRepository = paymentRepository;
    }

    // =====================================================
    // APPOINTMENT HISTORY
    // =====================================================

    public Page<AppointmentHistoryDTO> getAppointmentHistory(
            String patientEmail,
            LocalDate startDate,
            LocalDate endDate,
            AppointmentStatus status,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size,
                Sort.by("appointmentTime").descending());

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59);

        Page<Appointment> appointments;

        if (status != null) {
            appointments =
                    appointmentRepository
                            .findByPatientEmailAndAppointmentTimeBetweenAndStatus(
                                    patientEmail, start, end, status, pageable);
        } else {
            appointments =
                    appointmentRepository
                            .findByPatientEmailAndAppointmentTimeBetween(
                                    patientEmail, start, end, pageable);
        }

        return appointments.map(a -> {

            Optional<Payment> payment =
                    paymentRepository.findByAppointment_IdAndStatus(
                            a.getId(), PaymentStatus.SUCCESS);

            String paymentStatus = payment.isPresent()
                    ? payment.get().getStatus().name()
                    : "NOT PAID";

            String specialization = "N/A";
            String hospitalName = "N/A";

            if (a.getDoctor() != null) {
                specialization = a.getDoctor().getSpecialization();

                if (a.getDoctor().getHospital() != null) {
                    hospitalName = a.getDoctor().getHospital().getName();
                }
            }

            return new AppointmentHistoryDTO(
                    a.getId(),
                    a.getDoctorName(),
                    specialization,
                    hospitalName,
                    a.getAppointmentTime().toLocalDate(),
                    a.getAppointmentTime().toLocalTime(),
                    a.getStatus().name(),
                    a.getConsultationFee(),
                    paymentStatus
            );
        });
    }

    // =====================================================
    // PAYMENT HISTORY
    // =====================================================

    public Page<PaymentHistoryDTO> getPaymentHistory(
            String patientEmail,
            LocalDate startDate,
            LocalDate endDate,
            PaymentStatus status,
            int page,
            int size) {

        Pageable pageable = PageRequest.of(page, size,
                Sort.by("createdAt").descending());

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(23, 59);

        Page<Payment> payments;

        if (status != null) {
            payments =
                    paymentRepository
                            .findByAppointment_PatientEmailAndCreatedAtBetweenAndStatus(
                                    patientEmail, start, end, status, pageable);
        } else {
            payments =
                    paymentRepository
                            .findByAppointment_PatientEmailAndCreatedAtBetween(
                                    patientEmail, start, end, pageable);
        }

        return payments.map(p ->
                new PaymentHistoryDTO(
                        p.getId(),
                        p.getAppointment().getId(),
                        p.getAppointment().getDoctorName(),
                        p.getPaidAmount(),
                        "RAZORPAY",
                        p.getStatus().name(),
                        p.getCreatedAt(),
                        p.getRazorpayPaymentId()
                )
        );
    }

    // =====================================================
    // PATIENT ANALYTICS
    // =====================================================

    public List<PatientAnalyticsDTO> getPatientAnalytics(String patientEmail) {

        List<Object[]> appointmentData =
                appointmentRepository.getMonthlyAppointmentAnalytics(patientEmail);

        List<Object[]> spendingData =
                paymentRepository.getMonthlySpendingAnalytics(patientEmail);

        Map<String, Long> appointmentMap = new HashMap<>();
        for (Object[] row : appointmentData) {
            appointmentMap.put((String) row[0], (Long) row[1]);
        }

        Map<String, Double> spendingMap = new HashMap<>();
        for (Object[] row : spendingData) {
            spendingMap.put((String) row[0], (Double) row[1]);
        }

        Set<String> allMonths = new TreeSet<>();
        allMonths.addAll(appointmentMap.keySet());
        allMonths.addAll(spendingMap.keySet());

        List<PatientAnalyticsDTO> result = new ArrayList<>();

        for (String month : allMonths) {
            result.add(new PatientAnalyticsDTO(
                    month,
                    appointmentMap.getOrDefault(month, 0L),
                    spendingMap.getOrDefault(month, 0.0)
            ));
        }

        return result;
    }

    // =====================================================
    // REFUND SUMMARY
    // =====================================================

    public RefundSummaryDTO getRefundSummary(String patientEmail) {

        Object[] result =
                paymentRepository.getRefundSummary(patientEmail);

        Double totalRefunded = (Double) result[0];
        Long refundCount = (Long) result[1];
        Double remainingAmount = (Double) result[2];

        return new RefundSummaryDTO(
                totalRefunded,
                refundCount,
                remainingAmount
        );
    }

    // =====================================================
    // PDF INVOICE
    // =====================================================

    public byte[] generateInvoice(Long paymentId) {

        try {
            Payment payment = paymentRepository.findById(paymentId)
                    .orElseThrow(() ->
                            new RuntimeException("Payment not found"));

            Document document = new Document();
            ByteArrayOutputStream out = new ByteArrayOutputStream();

            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("MEDICAL APPOINTMENT INVOICE"));
            document.add(new Paragraph("--------------------------------------------------"));
            document.add(new Paragraph("Invoice Number: " + payment.getInvoiceNumber()));
            document.add(new Paragraph("Payment ID: " + payment.getRazorpayPaymentId()));
            document.add(new Paragraph("Patient: " + payment.getAppointment().getPatientEmail()));
            document.add(new Paragraph("Doctor: " + payment.getAppointment().getDoctorName()));
            document.add(new Paragraph("Hospital: " +
                    (payment.getAppointment().getDoctor() != null &&
                     payment.getAppointment().getDoctor().getHospital() != null
                            ? payment.getAppointment().getDoctor().getHospital().getName()
                            : "N/A")));
            document.add(new Paragraph("Appointment Time: " + payment.getAppointment().getAppointmentTime()));
            document.add(new Paragraph("Amount Paid: ₹ " + payment.getPaidAmount()));
            document.add(new Paragraph("Platform Fee: ₹ " + payment.getPlatformFee()));
            document.add(new Paragraph("Doctor Earning: ₹ " + payment.getDoctorEarning()));
            document.add(new Paragraph("Status: " + payment.getStatus().name()));
            document.add(new Paragraph("Payment Date: " + payment.getCreatedAt()));

            document.close();
            return out.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Error generating invoice", e);
        }
    }
}