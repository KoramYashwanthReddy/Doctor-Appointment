package com.yashwanth.doctor.service;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    public NotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendEmail(String to, String message) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, false, StandardCharsets.UTF_8.name());

            helper.setTo(to);
            helper.setSubject("Doc JeevaCare notification");
            helper.setText(message, false);

            mailSender.send(mimeMessage);
        } catch (Exception ignored) {
            // Notifications must never break the main business flow.
        }
    }

    public void sendSMS(String phone, String message) {
        // SMS provider integration can be added later if needed.
    }

    public void notifyPaymentSuccess(String email) {
        sendEmail(email, "Your payment was successful.");
    }

    public void notifyRefund(String email) {
        sendEmail(email, "Your refund has been processed.");
    }
}
