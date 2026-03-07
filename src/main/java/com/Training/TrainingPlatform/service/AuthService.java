package com.Training.TrainingPlatform.service;

import com.Training.TrainingPlatform.dto.AuthRequest;
import com.Training.TrainingPlatform.dto.AuthResponse;
import com.Training.TrainingPlatform.dto.ForgotPasswordRequest;
import com.Training.TrainingPlatform.dto.RegisterRequest;
import com.Training.TrainingPlatform.dto.ResetPasswordRequest;
import com.Training.TrainingPlatform.dto.UserResponse;
import com.Training.TrainingPlatform.entity.PasswordResetToken;
import com.Training.TrainingPlatform.entity.Role;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.exception.BadRequestException;
import com.Training.TrainingPlatform.exception.ResourceNotFoundException;
import com.Training.TrainingPlatform.repository.PasswordResetTokenRepository;
import com.Training.TrainingPlatform.repository.UserRepository;
import com.Training.TrainingPlatform.security.JwtUtil;
import com.Training.TrainingPlatform.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.mail.MailException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtUtil jwtUtil;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailService emailService;

    @Value("${app.password-reset.expiration-minutes:30}")
    private long resetTokenExpirationMinutes;

    @Value("${app.password-reset.frontend-url:http://localhost:4200/reset-password}")
    private String resetPasswordFrontendUrl;

    @Value("${app.password-reset.require-email-delivery:true}")
    private boolean requireEmailDelivery;

    @Value("${app.password-reset.debug-return-token:false}")
    private boolean returnResetTokenInResponse;

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("Email already in use");
        }
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BadRequestException("Phone number already in use");
        }

        User user = User.builder()
                .name(request.getName())
                .email(normalizedEmail)
                .phoneNumber(request.getPhoneNumber())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_USER)
                .build();

        User savedUser = userRepository.save(user);
        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtUtil.generateToken(userDetails);
        return new AuthResponse(token, UserResponse.fromEntity(savedUser));
    }

    public AuthResponse login(AuthRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new BadRequestException("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(token, UserResponse.fromEntity(user));
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("No user registered with this email"));

        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(resetTokenExpirationMinutes))
                .used(false)
                .build();

        String resetUrl = resetPasswordFrontendUrl + "?token=" + token;
        try {
            emailService.sendPasswordResetEmail(user.getEmail(), resetUrl);
        } catch (MailAuthenticationException ex) {
            if (requireEmailDelivery) {
                throw new BadRequestException("SMTP authentication failed. Use correct Gmail address and App Password.");
            }
            log.warn("SMTP authentication failed for forgot password. Continuing because require-email-delivery=false");
        } catch (MailException ex) {
            if (requireEmailDelivery) {
                throw new BadRequestException("Unable to send reset email right now. Please try again.");
            }
            log.warn("Unable to send forgot-password email. Continuing because require-email-delivery=false");
        }

        passwordResetTokenRepository.deleteByUser(user);
        passwordResetTokenRepository.save(resetToken);
        return returnResetTokenInResponse ? token : null;
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid reset token"));

        if (resetToken.isUsed() || resetToken.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Reset token is expired or already used");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        resetToken.setUsed(true);

        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}
