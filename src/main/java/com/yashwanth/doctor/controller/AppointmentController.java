package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.*;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.service.AppointmentService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

 // =====================================================
 // PATIENT - BOOK (FINAL VERSION WITH EMAIL + NAME)
 // =====================================================
 @PostMapping("/appointments/book")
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

     return ResponseEntity.ok(
             appointmentService.bookAppointment(
                     request.getPatientEmail(),
                     request.getDoctorName(),
                     request.getAppointmentTime(),
                     request.getPatientName()
             )
     );
 }

    // =====================================================
    // PATIENT - RESCHEDULE
    // =====================================================
    @PatchMapping("/patient/appointments/{id}/reschedule")
    public ResponseEntity<Appointment> reschedule(
            @PathVariable Long id,
            @RequestBody RescheduleRequestDTO request,
            Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.rescheduleAppointment(
                        id,
                        authentication.getName(),
                        LocalDateTime.parse(request.getNewTime()),
                        "PATIENT"
                )
        );
    }

    // =====================================================
    // PATIENT - CANCEL
    // =====================================================
    @PatchMapping("/patient/appointments/{id}/cancel")
    public ResponseEntity<Appointment> cancel(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.cancelAppointment(
                        id,
                        authentication.getName()
                )
        );
    }

    // =====================================================
    // PATIENT - HISTORY
    // =====================================================
    @GetMapping("/patient/appointments/{id}/history")
    public ResponseEntity<Page<RescheduleHistory>> patientHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.getRescheduleHistory(
                        id,
                        authentication.getName(),
                        "PATIENT",
                        page,
                        size
                )
        );
    }

    // =====================================================
    // DOCTOR - BLOCK TIME
    // =====================================================
    @PostMapping("/doctor/block")
    public ResponseEntity<String> blockTime(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime start,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime end,
            Authentication authentication) {

        appointmentService.blockDoctorTime(
                authentication.getName(),
                start,
                end
        );

        return ResponseEntity.ok("Doctor time blocked successfully");
    }

    // =====================================================
    // DOCTOR - APPROVE
    // =====================================================
    @PatchMapping("/doctor/appointments/{id}/approve")
    public ResponseEntity<Appointment> approve(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.approveAppointment(
                        id,
                        authentication.getName()
                )
        );
    }

    // =====================================================
    // DOCTOR - REJECT
    // =====================================================
    @PatchMapping("/doctor/appointments/{id}/reject")
    public ResponseEntity<Appointment> reject(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.rejectAppointment(
                        id,
                        authentication.getName()
                )
        );
    }

    // =====================================================
    // DOCTOR - COMPLETE
    // =====================================================
    @PatchMapping("/doctor/appointments/{id}/complete")
    public ResponseEntity<Appointment> complete(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.completeAppointment(
                        id,
                        authentication.getName()
                )
        );
    }

    // =====================================================
    // ADMIN - FILTER
    // =====================================================
    @GetMapping("/admin/appointments")
    public ResponseEntity<Page<AppointmentResponseDTO>> filterAppointments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String doctorName,
            @RequestParam(required = false) String patientEmail,
            @RequestParam(required = false) AppointmentStatus status,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endDate,
            @RequestParam(defaultValue = "appointmentTime") String sortField,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        return ResponseEntity.ok(
                appointmentService.filterAppointments(
                        page,
                        size,
                        doctorName,
                        patientEmail,
                        status,
                        startDate,
                        endDate,
                        sortField,
                        sortDirection
                )
        );
    }

    // =====================================================
    // ADMIN - APPOINTMENT DASHBOARD (RENAMED TO AVOID CONFLICT)
    // =====================================================
    @GetMapping("/admin/appointments/dashboard")
    public ResponseEntity<DashboardResponseDTO> dashboard() {
        return ResponseEntity.ok(
                appointmentService.getDashboard()
        );
    }

    // =====================================================
    // ADMIN - APPOINTMENT ANALYTICS (RENAMED)
    // =====================================================
    @GetMapping("/admin/appointments/analytics")
    public ResponseEntity<AnalyticsDTO> analytics() {
        return ResponseEntity.ok(
                appointmentService.getAnalytics()
        );
    }

    // =====================================================
    // ADMIN - MONTHLY REVENUE (RENAMED)
    // =====================================================
    @GetMapping("/admin/appointments/revenue/monthly")
    public ResponseEntity<Double> monthlyRevenue(
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                appointmentService.getMonthlyRevenue(year, month)
        );
    }

    // =====================================================
    // ADMIN - EXPORT EXCEL
    // =====================================================
    @GetMapping("/admin/export/excel")
    public ResponseEntity<byte[]> exportExcel() throws Exception {

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=appointments.xlsx")
                .body(appointmentService.exportExcel());
    }

    // =====================================================
    // ADMIN - EXPORT PDF
    // =====================================================
    @GetMapping("/admin/export/pdf")
    public ResponseEntity<byte[]> exportPdf() throws Exception {

        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=appointments.pdf")
                .body(appointmentService.exportPdf());
    }

    // =====================================================
    // FULL DOCTOR EARNINGS
    // =====================================================
    @GetMapping("/earnings/{doctorName}/full")
    public ResponseEntity<DoctorFullEarningsDTO> getDoctorFullEarnings(
            @PathVariable String doctorName) {

        return ResponseEntity.ok(
                appointmentService.getDoctorFullEarnings(doctorName)
        );
    }

    // =====================================================
    // DOCTOR - GET AVAILABLE SLOTS
    // =====================================================
    @GetMapping("/doctor/slots")
    public ResponseEntity<List<LocalDateTime>> getSlots(
            @RequestParam String doctorName,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime date) {

        return ResponseEntity.ok(
                appointmentService.getAvailableSlots(doctorName, date)
        );
    }
}