package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.*;
import com.yashwanth.doctor.entity.*;
import com.yashwanth.doctor.repository.UserRepository;
import com.yashwanth.doctor.service.*;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AppointmentService appointmentService;
    private final DoctorService doctorService;
    private final RefundService refundService;
    private final PaymentService paymentService;
    private final HospitalService hospitalService;

    // ✅ NEW
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // ✅ NEW – Commission Analytics
    private final CommissionAnalyticsService commissionAnalyticsService;

    public AdminController(AppointmentService appointmentService,
                           DoctorService doctorService,
                           RefundService refundService,
                           PaymentService paymentService,
                           HospitalService hospitalService,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           CommissionAnalyticsService commissionAnalyticsService) {

        this.appointmentService = appointmentService;
        this.doctorService = doctorService;
        this.refundService = refundService;
        this.paymentService = paymentService;
        this.hospitalService = hospitalService;

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

        this.commissionAnalyticsService = commissionAnalyticsService; // ✅
    }

    // ============================
    // DASHBOARD
    // ============================
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponseDTO> dashboard() {
        return ResponseEntity.ok(appointmentService.getDashboard());
    }

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsDTO> analytics() {
        return ResponseEntity.ok(appointmentService.getAnalytics());
    }

    // ============================
    // MONTHLY REVENUE
    // ============================
    @GetMapping("/revenue/monthly")
    public ResponseEntity<Double> monthlyRevenue(
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(
                appointmentService.getMonthlyRevenue(year, month)
        );
    }

    // ============================
    // HOSPITAL COMMISSION ANALYTICS ✅ ADDED
    // ============================
    @GetMapping("/analytics/hospital")
    public ResponseEntity<List<HospitalCommissionDTO>> hospitalAnalytics() {

        return ResponseEntity.ok(
                commissionAnalyticsService.hospitalGroupedAnalytics()
        );
    }

    // ============================
    // DOCTOR MANAGEMENT
    // ============================
    @PostMapping("/doctor")
    public ResponseEntity<Doctor> addDoctor(@RequestBody Doctor doctor) {

        boolean isNewUser = !userRepository.existsByEmail(doctor.getEmail());
        User user = userRepository.findByEmail(doctor.getEmail()).orElseGet(User::new);
        user.setName(doctor.getName());
        user.setEmail(doctor.getEmail());
        user.setRole(Role.DOCTOR);
        if (isNewUser) {
            user.setPassword(passwordEncoder.encode("123456"));
        }
        userRepository.save(user);

        doctor.setUser(user);
        Doctor savedDoctor = doctorService.addDoctor(doctor);

        return ResponseEntity.ok(savedDoctor);
    }

    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.getAllDoctors());
    }

    // ============================
    // HOSPITAL MANAGEMENT
    // ============================
    @PostMapping("/hospital")
    public ResponseEntity<Hospital> createHospital(
            @RequestBody Hospital hospital) {

        return ResponseEntity.ok(
                hospitalService.createHospital(hospital)
        );
    }

    @GetMapping("/hospitals")
    public ResponseEntity<List<Hospital>> getAllHospitals() {

        return ResponseEntity.ok(
                hospitalService.getAllHospitals()
        );
    }

    // ============================
    // DOCTOR EARNINGS
    // ============================
    @GetMapping("/earnings/{doctorName}/full")
    public ResponseEntity<DoctorFullEarningsDTO> fullEarnings(
            @PathVariable String doctorName) {

        return ResponseEntity.ok(
                appointmentService.getDoctorFullEarnings(doctorName)
        );
    }

    // ============================
    // ADMIN FORCED REFUND
    // ============================
    @PostMapping("/refund/{paymentId}")
    public ResponseEntity<String> refund(
            @PathVariable Long paymentId,
            @RequestParam double amount) {

        refundService.refund(paymentId, amount, "ADMIN", true);
        return ResponseEntity.ok("Admin refund processed");
    }

    // ============================
    // ALL PAYMENTS
    // ============================
    @GetMapping("/payments")
    public ResponseEntity<List<Payment>> allPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    // ============================
    // REFUND HISTORY
    // ============================
    @GetMapping("/refunds/{paymentId}")
    public ResponseEntity<List<RefundHistory>> refundHistory(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                refundService.getRefundHistory(paymentId)
        );
    }
}
