package com.camerounaventure.module.auth.service;

import com.camerounaventure.config.JwtConfig;
import com.camerounaventure.module.auth.dto.request.*;
import com.camerounaventure.module.auth.dto.response.AuthResponse;
import com.camerounaventure.module.auth.entity.Role;
import com.camerounaventure.module.auth.repository.RoleRepository;
import com.camerounaventure.module.notification.service.NotificationService;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.module.user.mapper.UserMapper;
import com.camerounaventure.module.user.repository.UserRepository;
import com.camerounaventure.shared.enums.RoleName;
import com.camerounaventure.shared.exception.BusinessException;
import com.camerounaventure.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;
    private final UserMapper userMapper;
    private final NotificationService notificationService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Un compte avec cet email existe déjà", 409);
        }

        Role clientRole = roleRepository.findByName(RoleName.CLIENT)
                .orElseThrow(() -> new BusinessException("Rôle CLIENT introuvable", 500));

        String verificationToken = UUID.randomUUID().toString();

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setRole(clientRole);
        user.setEmailVerificationToken(verificationToken);

        userRepository.save(user);
        notificationService.sendEmailVerification(user, verificationToken);

        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Email ou mot de passe incorrect"));

        if (!user.isAccountNonLocked()) {
            throw new LockedException("Compte temporairement verrouillé. Réessayez dans quelques minutes.");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= 5) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(15));
                log.warn("Compte {} verrouillé après {} tentatives échouées", user.getEmail(), user.getFailedLoginAttempts());
            }
            userRepository.save(user);
            throw new BadCredentialsException("Email ou mot de passe incorrect");
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        return buildAuthResponse(user);
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        if (!jwtConfig.validateToken(request.getRefreshToken())) {
            throw new BusinessException("Refresh token invalide ou expiré", 401);
        }

        String email = jwtConfig.extractUsername(request.getRefreshToken());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Utilisateur introuvable", 401));

        return buildAuthResponse(user);
    }

    @Override
    public void logout(String token) {
        log.info("Logout — token invalidé (blacklist à implémenter si nécessaire)");
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElse(null);

        // Ne pas révéler si l'email existe ou non
        if (user == null) return;

        String resetToken = UUID.randomUUID().toString();
        user.setResetPasswordToken(resetToken);
        user.setResetPasswordTokenExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);

        notificationService.sendPasswordResetEmail(user, resetToken);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        User user = userRepository.findByResetPasswordToken(request.getToken())
                .orElseThrow(() -> new BusinessException("Token de réinitialisation invalide", 400));

        if (user.getResetPasswordTokenExpiry() == null ||
                user.getResetPasswordTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Token de réinitialisation expiré", 400);
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setResetPasswordToken(null);
        user.setResetPasswordTokenExpiry(null);
        userRepository.save(user);
    }

    @Override
    public void verifyEmail(String token) {
        User user = userRepository.findByEmailVerificationToken(token)
                .orElseThrow(() -> new BusinessException("Token de vérification invalide", 400));

        user.setEmailVerified(true);
        user.setEmailVerificationToken(null);
        userRepository.save(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        return AuthResponse.builder()
                .accessToken(jwtConfig.generateAccessToken(user))
                .refreshToken(jwtConfig.generateRefreshToken(user))
                .user(userMapper.toSummaryResponse(user))
                .build();
    }
}
