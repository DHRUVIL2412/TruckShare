package com.truckshare.service;

import com.truckshare.config.JwtTokenProvider;
import com.truckshare.dto.AuthResponse;
import com.truckshare.dto.LoginRequest;
import com.truckshare.dto.RegisterRequest;
import com.truckshare.entity.Role;
import com.truckshare.entity.User;
import com.truckshare.entity.TransporterDoc;
import com.truckshare.entity.VerificationStatus;
import com.truckshare.repository.UserRepository;
import com.truckshare.repository.TransporterDocRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TransporterDocRepository docRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public UserService(UserRepository userRepository,
                       TransporterDocRepository docRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.docRepository = docRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }



    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already in use");
        }

        VerificationStatus status = (request.getRole() == Role.TRANSPORTER)
                ? VerificationStatus.PENDING
                : VerificationStatus.APPROVED;

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .verificationStatus(status)
                .build();

        User savedUser = userRepository.save(user);

        if (request.getRole() == Role.TRANSPORTER) {
            if (request.getLicenseNumber() == null || request.getLicenseNumber().trim().isEmpty()) {
                throw new IllegalArgumentException("License number is required for Transporters");
            }
            if (request.getVerificationDocUrl() == null || request.getVerificationDocUrl().trim().isEmpty()) {
                throw new IllegalArgumentException("Verification document URL is required for Transporters");
            }

            TransporterDoc doc = TransporterDoc.builder()
                    .userId(savedUser.getId())
                    .licenseNumber(request.getLicenseNumber())
                    .verificationDocUrl(request.getVerificationDocUrl())
                    .status(VerificationStatus.PENDING)
                    .build();
            docRepository.save(doc);
        }

        String token = tokenProvider.generateToken(savedUser.getEmail(), savedUser.getRole().name());
        return new AuthResponse(token, savedUser.getEmail(), savedUser.getRole(), savedUser.getVerificationStatus());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = tokenProvider.generateToken(user.getEmail(), user.getRole().name());
        return new AuthResponse(token, user.getEmail(), user.getRole(), user.getVerificationStatus());
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
