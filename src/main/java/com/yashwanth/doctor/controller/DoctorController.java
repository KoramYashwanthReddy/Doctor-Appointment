package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.DoctorAnalyticsDTO;
import com.yashwanth.doctor.entity.Doctor;
import com.yashwanth.doctor.entity.Payment;
import com.yashwanth.doctor.service.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctor")
public class DoctorController {

    private final DoctorService doctorService;
    private final PaymentService paymentService;

    public DoctorController(DoctorService doctorService,
                            PaymentService paymentService) {
        this.doctorService = doctorService;
        this.paymentService = paymentService;
    }

    @GetMapping("/doctors")
    public List<?> getAllDoctors() {
        return doctorService.getAllDoctors();
    }
    
    
 // ======================================
 // ADMIN - DOCTOR ANALYTICS
 // ======================================
 @GetMapping("/admin/doctors/{id}/analytics")
 public ResponseEntity<?> getDoctorAnalytics(@PathVariable Long id) {

     Doctor doctor = doctorService.getDoctorById(id);

     return ResponseEntity.ok(
             new DoctorAnalyticsDTO(
                     doctor.getAverageRating(),
                     doctor.getTotalReviews(),
                     doctor.getTotalAppointments(),
                     doctor.getCompletedAppointments(),
                     doctor.getCancelledAppointments(),
                     doctor.getPerformanceIndex()
             )
     );
 }

    // ============================
    // DOCTOR PAYMENT HISTORY
    // ============================
    @GetMapping("/payments")
    public List<Payment> doctorPayments(
            @RequestParam String doctorName) {

        return paymentService.getDoctorPayments(doctorName);
    }
}