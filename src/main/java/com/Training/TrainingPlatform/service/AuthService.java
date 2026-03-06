package com.Training.TrainingPlatform.service;

import com.Training.TrainingPlatform.dto.AuthRequest;
import com.Training.TrainingPlatform.dto.AuthResponse;
import com.Training.TrainingPlatform.dto.RegisterRequest;
import com.Training.TrainingPlatform.dto.UserResponse;
import com.Training.TrainingPlatform.entity.Role;
import com.Training.TrainingPlatform.entity.User;
import com.Training.TrainingPlatform.exception.BadRequestException;
import com.Training.TrainingPlatform.repository.UserRepository;
import com.Training.TrainingPlatform.security.JwtUtil;
import com.Training.TrainingPlatform.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsServiceImpl userDetailsService;
    private final JwtUtil jwtUtil;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_USER)
                .build();

        User savedUser = userRepository.save(user);
        UserDetails userDetails = userDetailsService.loadUserByUsername(savedUser.getEmail());
        String token = jwtUtil.generateToken(userDetails);
        return new AuthResponse(token, UserResponse.fromEntity(savedUser));
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return new AuthResponse(token, UserResponse.fromEntity(user));
    }
}
