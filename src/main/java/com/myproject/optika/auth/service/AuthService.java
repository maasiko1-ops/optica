package com.myproject.optika.auth.service;

import com.myproject.optika.auth.dto.*;
import com.myproject.optika.auth.entity.*;
import com.myproject.optika.auth.repository.*;
import com.myproject.optika.auth.security.JwtTokenProvider;
import com.myproject.optika.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    @Transactional
    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BusinessException("Email уже зарегистрирован", HttpStatus.CONFLICT, "EMAIL_TAKEN");
        }
        if (request.phone() != null && userRepository.existsByPhone(request.phone())) {
            throw new BusinessException("Телефон уже зарегистрирован", HttpStatus.CONFLICT, "PHONE_TAKEN");
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new BusinessException("Роль не найдена", HttpStatus.INTERNAL_SERVER_ERROR));

        User user = new User();
        user.setEmail(request.email());
        user.setPhone(request.phone());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.getRoles().add(userRole);

        userRepository.save(user);
        return buildTokenResponse(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.login())
                .or(() -> userRepository.findByPhone(request.login()))
                .orElseThrow(() -> new BusinessException("Неверный логин или пароль", HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("Неверный логин или пароль", HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS");
        }
        if (!user.isActive()) {
            throw new BusinessException("Аккаунт заблокирован", HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED");
        }

        return buildTokenResponse(user);
    }

    @Transactional
    public TokenResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new BusinessException("Refresh token недействителен", HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN"));

        if (stored.isExpired()) {
            refreshTokenRepository.delete(stored);
            throw new BusinessException("Refresh token истёк", HttpStatus.UNAUTHORIZED, "REFRESH_TOKEN_EXPIRED");
        }

        refreshTokenRepository.delete(stored);
        return buildTokenResponse(stored.getUser());
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken())
                .ifPresent(refreshTokenRepository::delete);
    }

    @Transactional
    public void recoverPassword(RecoverPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setToken(UUID.randomUUID().toString());
            resetToken.setUser(user);
            resetToken.setExpiresAt(LocalDateTime.now().plusHours(24));
            passwordResetTokenRepository.save(resetToken);

            log.info("[PASSWORD RECOVERY] Ссылка для сброса пароля пользователя {}: /reset-password?token={}",
                    user.getEmail(), resetToken.getToken());
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository
                .findByTokenAndUsedFalse(request.token())
                .orElseThrow(() -> new BusinessException("Токен недействителен или уже использован",
                        HttpStatus.BAD_REQUEST, "INVALID_RESET_TOKEN"));

        if (resetToken.isExpired()) {
            throw new BusinessException("Токен истёк", HttpStatus.BAD_REQUEST, "RESET_TOKEN_EXPIRED");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        resetToken.setUsed(true);
        passwordResetTokenRepository.save(resetToken);

        refreshTokenRepository.deleteAllByUserId(user.getId());
    }

    private TokenResponse buildTokenResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(r -> r.getName().name())
                .toList();

        String accessToken = jwtTokenProvider.generateAccessToken(
                user.getId(), roles, user.getEmail(), user.getFirstName(), user.getLastName());

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUser(user);
        refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000));
        refreshTokenRepository.save(refreshToken);

        return TokenResponse.of(accessToken, refreshToken.getToken());
    }
}
