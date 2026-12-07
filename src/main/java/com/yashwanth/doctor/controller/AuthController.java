package com.yashwanth.doctor.controller;

import com.yashwanth.doctor.dto.LoginRequest;
import com.yashwanth.doctor.dto.ForgotPasswordRequest;
import com.yashwanth.doctor.dto.OtpVerificationRequest;
import com.yashwanth.doctor.dto.RegisterRequest;
import com.yashwanth.doctor.dto.ResetPasswordRequest;
import com.yashwanth.doctor.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // Allow frontend (React) to connect later
public class AuthController {

    private final AuthService authService;

    // Constructor Injection
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ================= REGISTER =================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

        String response = authService.register(request);

        return ResponseEntity.ok().body(response);
    }

    @PostMapping("/register/verify")
    public ResponseEntity<?> verifyRegistration(@RequestBody OtpVerificationRequest request) {
        String response = authService.verifyRegistration(request);
        return ResponseEntity.ok().body(response);
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        String token = authService.login(request);

        return ResponseEntity.ok().body(token);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        String response = authService.requestPasswordReset(request);
        return ResponseEntity.accepted().body(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequest request) {
        String response = authService.resetPassword(request);
        return ResponseEntity.ok(response);
    }
}
