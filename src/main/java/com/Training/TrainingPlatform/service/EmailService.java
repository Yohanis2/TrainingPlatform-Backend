package com.Training.TrainingPlatform.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:no-reply@trainingplatform.local}")
    private String fromAddress;

    @Value("${spring.mail.username:}")
    private String smtpUsername;

    public void sendPasswordResetEmail(String to, String resetUrl) {
        String effectiveFrom = (fromAddress == null || fromAddress.isBlank()) ? smtpUsername : fromAddress;
        SimpleMailMessage message = new SimpleMailMessage();
        if (effectiveFrom != null && !effectiveFrom.isBlank()) {
            message.setFrom(effectiveFrom);
        }
        message.setTo(to);
        message.setSubject("Training Platform password reset");
        message.setText("Use this link to reset your password: " + resetUrl + "\nThis link expires in 30 minutes.");

        mailSender.send(message);
        log.info("Password reset email sent to {}", to);
    }
}
