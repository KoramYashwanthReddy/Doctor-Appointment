package com.yashwanth.doctor.service;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendInvoice(String to,
                            String subject,
                            String content,
                            byte[] pdfAttachment) throws Exception {

        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper =
                new MimeMessageHelper(message, true);

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content);
        helper.addAttachment(
                "Invoice.pdf",
                new ByteArrayResource(pdfAttachment)
        );

        mailSender.send(message);
    }

    public void sendOtpVerification(String to, String name, String otp) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

        helper.setTo(to);
        helper.setSubject("Your Doc JeevaCare verification code");
        helper.setText(
                "Hi " + name + ",\n\n" +
                "Your verification code is: " + otp + "\n\n" +
                "This code expires in 10 minutes.\n" +
                "If you did not request this code, you can ignore this email.",
                false
        );

        mailSender.send(message);
    }

    public void sendWelcomeEmail(String to, String name) throws Exception {
        sendSimpleEmail(
                to,
                "Welcome to Doc JeevaCare",
                "Hi " + name + ",\n\n" +
                        "Your account is now active.\n" +
                        "You can log in and start booking appointments anytime.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendLoginEmail(String to, String name) throws Exception {
        sendSimpleEmail(
                to,
                "Login successful",
                "Hi " + name + ",\n\n" +
                        "Your account was signed in successfully.\n" +
                        "If this was not you, please change your password.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendPasswordResetEmail(String to,
                                       String name,
                                       String resetLink,
                                       LocalDateTime expiresAt) throws Exception {
        sendSimpleEmail(
                to,
                "Reset your Doc JeevaCare password",
                "Hi " + displayName(name, to) + ",\n\n" +
                        "We received a request to reset your password.\n" +
                        "Use the link below to create a new password:\n" +
                        resetLink + "\n\n" +
                        "This link expires at " + formatDateTime(expiresAt) + ".\n" +
                        "If you did not request this, you can ignore this email.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentBookedEmail(String patientEmail,
                                           String patientName,
                                           String doctorName,
                                           LocalDateTime appointmentTime,
                                           Double consultationFee) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Appointment booked successfully",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your appointment with Dr. " + doctorName + " has been booked for " + formatDateTime(appointmentTime) + ".\n" +
                        "Consultation fee: ₹" + amount(consultationFee) + "\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentBookedToDoctor(String doctorEmail,
                                              String doctorName,
                                              String patientEmail,
                                              LocalDateTime appointmentTime) throws Exception {
        if (doctorEmail == null || doctorEmail.isBlank()) {
            return;
        }
        sendSimpleEmail(
                doctorEmail,
                "New appointment booked",
                "Hi Dr. " + doctorName + ",\n\n" +
                        "A new appointment was booked by " + patientEmail + " for " + formatDateTime(appointmentTime) + ".\n\n" +
                "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentUpdatedToDoctor(String doctorEmail,
                                               String doctorName,
                                               String patientEmail,
                                               LocalDateTime oldTime,
                                               LocalDateTime newTime) throws Exception {
        if (doctorEmail == null || doctorEmail.isBlank()) {
            return;
        }
        sendSimpleEmail(
                doctorEmail,
                "Appointment rescheduled",
                "Hi Dr. " + doctorName + ",\n\n" +
                        "The appointment for " + patientEmail + " has been rescheduled.\n" +
                        "Previous time: " + formatDateTime(oldTime) + "\n" +
                        "New time: " + formatDateTime(newTime) + "\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentRescheduledEmail(String patientEmail,
                                                String patientName,
                                                String doctorName,
                                                LocalDateTime oldTime,
                                                LocalDateTime newTime) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Appointment rescheduled",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your appointment with Dr. " + doctorName + " has been rescheduled.\n" +
                        "Previous time: " + formatDateTime(oldTime) + "\n" +
                        "New time: " + formatDateTime(newTime) + "\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentCancelledEmail(String patientEmail,
                                              String patientName,
                                              String doctorName,
                                              LocalDateTime appointmentTime,
                                              String reason) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Appointment cancelled",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your appointment with Dr. " + doctorName + " for " + formatDateTime(appointmentTime) + " has been cancelled.\n" +
                        "Reason: " + reason + "\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentApprovedEmail(String patientEmail,
                                             String patientName,
                                             String doctorName,
                                             LocalDateTime appointmentTime) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Appointment approved",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your appointment with Dr. " + doctorName + " for " + formatDateTime(appointmentTime) + " has been approved.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentRejectedEmail(String patientEmail,
                                             String patientName,
                                             String doctorName,
                                             LocalDateTime appointmentTime) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Appointment rejected",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your appointment with Dr. " + doctorName + " for " + formatDateTime(appointmentTime) + " has been rejected.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendAppointmentCompletedEmail(String patientEmail,
                                              String patientName,
                                              String doctorName,
                                              LocalDateTime appointmentTime) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Appointment completed",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your appointment with Dr. " + doctorName + " for " + formatDateTime(appointmentTime) + " has been marked completed.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendPaymentInitiatedEmail(String patientEmail,
                                          String patientName,
                                          String doctorName,
                                          LocalDateTime appointmentTime,
                                          Double amount) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Payment initiated",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your payment for the appointment with Dr. " + doctorName + " at " + formatDateTime(appointmentTime) + " is now pending.\n" +
                        "Amount: ₹" + amount(amount) + "\n\n" +
                        "Complete the payment within the lock window to confirm your slot.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendPaymentSuccessEmail(String patientEmail,
                                        String patientName,
                                        String doctorName,
                                        LocalDateTime appointmentTime,
                                        Double amount,
                                        String invoiceNumber) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Payment successful",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "Your payment for Dr. " + doctorName + " on " + formatDateTime(appointmentTime) + " was successful.\n" +
                        "Amount: ₹" + amount(amount) + "\n" +
                        "Invoice: " + (invoiceNumber == null ? "N/A" : invoiceNumber) + "\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    public void sendRefundEmail(String patientEmail,
                                String patientName,
                                String doctorName,
                                LocalDateTime appointmentTime,
                                Double amount) throws Exception {
        sendSimpleEmail(
                patientEmail,
                "Refund processed",
                "Hi " + displayName(patientName, patientEmail) + ",\n\n" +
                        "A refund of ₹" + amount(amount) + " for your appointment with Dr. " + doctorName + " at " + formatDateTime(appointmentTime) + " has been processed.\n\n" +
                        "Thanks,\nDoc JeevaCare Team"
        );
    }

    private void sendSimpleEmail(String to, String subject, String content) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, false);
        mailSender.send(message);
    }

    private String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null
                ? "N/A"
                : dateTime.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
    }

    private String amount(Double value) {
        return value == null ? "0.00" : String.format("%.2f", value);
    }

    private String displayName(String name, String fallback) {
        if (name != null && !name.isBlank()) {
            return name.trim();
        }
        return fallback;
    }
}
