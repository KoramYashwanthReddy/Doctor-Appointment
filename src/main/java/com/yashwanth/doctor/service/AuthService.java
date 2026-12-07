package com.yashwanth.doctor.service;

import com.yashwanth.doctor.dto.LoginRequest;
import com.yashwanth.doctor.dto.ForgotPasswordRequest;
import com.yashwanth.doctor.dto.OtpVerificationRequest;
import com.yashwanth.doctor.dto.RegisterRequest;
import com.yashwanth.doctor.dto.ResetPasswordRequest;
import com.yashwanth.doctor.entity.Role;
import com.yashwanth.doctor.entity.PendingRegistration;
import com.yashwanth.doctor.entity.Patient;
import com.yashwanth.doctor.entity.PasswordResetToken;
import com.yashwanth.doctor.entity.User;
import com.yashwanth.doctor.repository.PatientRepository;
import com.yashwanth.doctor.repository.PasswordResetTokenRepository;
import com.yashwanth.doctor.repository.PendingRegistrationRepository;
import com.yashwanth.doctor.repository.UserRepository;
import com.yashwanth.doctor.security.JwtUtil;
import com.yashwanth.doctor.service.EmailService;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PendingRegistrationRepository pendingRegistrationRepository;
    private final PatientRepository patientRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    @Value("${app.frontend.base-url:http://localhost:8080/doctor}")
    private String frontendBaseUrl;
    private final SecureRandom secureRandom = new SecureRandom();
    private static final int OTP_EXPIRY_MINUTES = 10;
    private static final int PASSWORD_RESET_EXPIRY_MINUTES = 30;

    public AuthService(UserRepository userRepository,
                       PendingRegistrationRepository pendingRegistrationRepository,
                       PatientRepository patientRepository,
                       PasswordResetTokenRepository passwordResetTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.pendingRegistrationRepository = pendingRegistrationRepository;
        this.patientRepository = patientRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    @Transactional
    public String register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (email.isBlank() || request.getName() == null || request.getName().isBlank() || request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, email, and password are required");
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        pendingRegistrationRepository.deleteByEmail(email);
        pendingRegistrationRepository.flush();

        PendingRegistration pending = new PendingRegistration();

        String otp = generateOtp();
        pending.setName(request.getName().trim());
        pending.setEmail(email);
        pending.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        pending.setOtpHash(passwordEncoder.encode(otp));
        pending.setOtpExpiresAt(LocalDateTime.now().plusMinutes(OTP_EXPIRY_MINUTES));
        pending.setAttempts(0);

        pendingRegistrationRepository.save(pending);

        try {
            emailService.sendOtpVerification(email, pending.getName(), otp);
        } catch (Exception ex) {
            return "Verification code generated for local testing: " + otp;
        }

        return "Verification code sent to your email.";
    }

    @Transactional
    public String verifyRegistration(OtpVerificationRequest request) {
        String email = normalizeEmail(request.getEmail());
        String otp = request.getOtp() == null ? "" : request.getOtp().trim();

        if (email.isBlank() || otp.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and OTP are required");
        }

        PendingRegistration pending = pendingRegistrationRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Verification request not found"));

        if (pending.getOtpExpiresAt() == null || pending.getOtpExpiresAt().isBefore(LocalDateTime.now())) {
            pendingRegistrationRepository.deleteByEmail(email);
            throw new ResponseStatusException(HttpStatus.GONE, "OTP expired. Please register again");
        }

        if (!passwordEncoder.matches(otp, pending.getOtpHash())) {
            pending.setAttempts((pending.getAttempts() == null ? 0 : pending.getAttempts()) + 1);
            pendingRegistrationRepository.save(pending);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid OTP");
        }

        if (userRepository.existsByEmail(email)) {
            pendingRegistrationRepository.deleteByEmail(email);
            return "Account already exists.";
        }

        User user = new User(
                pending.getName(),
                email,
                pending.getPasswordHash(),
                Role.PATIENT
        );

        userRepository.save(user);
        if (!patientRepository.existsByEmail(email)) {
            Patient patient = new Patient();
            patient.setName(pending.getName());
            patient.setEmail(email);
            patient.setUser(user);
            patientRepository.save(patient);
        }
        pendingRegistrationRepository.deleteByEmail(email);

        try {
            emailService.sendWelcomeEmail(user.getEmail(), user.getName());
        } catch (Exception ignored) {
            // Keep registration flow successful even if email delivery fails.
        }

        return "Account verified and registered successfully!";
    }

    public String login(LoginRequest request) {

        User user = userRepository.findByEmail(normalizeEmail(request.getEmail()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        // Generate token with role
        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        try {
            emailService.sendLoginEmail(user.getEmail(), user.getName());
        } catch (Exception ignored) {
            // Login must not fail because notifications are unavailable.
        }

        return token;
    }

    @Transactional
    public String requestPasswordReset(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        if (email.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }

        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            passwordResetTokenRepository.deleteByEmail(email);
            return "If the email exists, a password reset link has been sent.";
        }

        String rawToken = generateResetToken();
        String hashedToken = hashToken(rawToken);

        PasswordResetToken resetToken = passwordResetTokenRepository.findByEmail(email)
                .orElseGet(PasswordResetToken::new);
        resetToken.setEmail(email);
        resetToken.setTokenHash(hashedToken);
        resetToken.setExpiresAt(LocalDateTime.now().plusMinutes(PASSWORD_RESET_EXPIRY_MINUTES));
        resetToken.setUsedAt(null);
        passwordResetTokenRepository.save(resetToken);

        String resetLink = buildResetLink(email, rawToken);

        try {
            emailService.sendPasswordResetEmail(
                    user.getEmail(),
                    user.getName(),
                    resetLink,
                    resetToken.getExpiresAt()
            );
        } catch (Exception ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send password reset email right now"
            );
        }

        return "If the email exists, a password reset link has been sent.";
    }

    @Transactional
    public String resetPassword(ResetPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        String token = request.getToken() == null ? "" : request.getToken().trim();
        String newPassword = request.getNewPassword() == null ? "" : request.getNewPassword().trim();
        String confirmPassword = request.getConfirmPassword() == null ? "" : request.getConfirmPassword().trim();

        if (email.isBlank() || token.isBlank() || newPassword.isBlank() || confirmPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email, token, and password are required");
        }

        if (!newPassword.equals(confirmPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords do not match");
        }

        PasswordResetToken resetToken = passwordResetTokenRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reset link not found"));

        if (resetToken.getUsedAt() != null) {
            throw new ResponseStatusException(HttpStatus.GONE, "Reset link already used");
        }

        if (resetToken.getExpiresAt() == null || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            passwordResetTokenRepository.deleteByEmail(email);
            throw new ResponseStatusException(HttpStatus.GONE, "Reset link expired");
        }

        if (!hashToken(token).equals(resetToken.getTokenHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid reset token");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        resetToken.setUsedAt(LocalDateTime.now());
        passwordResetTokenRepository.save(resetToken);
        passwordResetTokenRepository.deleteByEmail(email);

        try {
            emailService.sendLoginEmail(user.getEmail(), user.getName());
        } catch (Exception ignored) {
            // Password reset success must not depend on email delivery.
        }

        return "Password reset successfully. You can now log in.";
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private String generateOtp() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }

    private String generateResetToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashed);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available", ex);
        }
    }

    private String buildResetLink(String email, String token) {
        return frontendBaseUrl + "/reset-password.html?email=" + urlEncode(email) + "&token=" + urlEncode(token);
    }

    private String urlEncode(String value) {
        try {
            return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return value;
        }
    }
}
