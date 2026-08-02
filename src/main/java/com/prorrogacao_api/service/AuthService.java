package com.prorrogacao_api.service;

import com.prorrogacao_api.dto.ForgotPasswordRequest;
import com.prorrogacao_api.dto.LoginRequest;
import com.prorrogacao_api.dto.LoginResponse;
import com.prorrogacao_api.dto.MessageResponse;
import com.prorrogacao_api.dto.RegisterRequest;
import com.prorrogacao_api.dto.ResendCodeRequest;
import com.prorrogacao_api.dto.ResetPasswordRequest;
import com.prorrogacao_api.dto.ResetTokenResponse;
import com.prorrogacao_api.dto.VerifyEmailRequest;
import com.prorrogacao_api.dto.VerifyForgotPasswordCodeRequest;
import com.prorrogacao_api.exception.DuplicateEmailException;
import com.prorrogacao_api.exception.EmailAlreadyVerifiedException;
import com.prorrogacao_api.exception.EmailNotVerifiedException;
import com.prorrogacao_api.exception.InvalidCredentialsException;
import com.prorrogacao_api.exception.InvalidPasswordResetCodeException;
import com.prorrogacao_api.exception.InvalidPasswordResetTokenException;
import com.prorrogacao_api.exception.InvalidVerificationCodeException;
import com.prorrogacao_api.exception.TokenRefreshException;
import com.prorrogacao_api.exception.UserNotFoundException;
import com.prorrogacao_api.model.PasswordResetToken;
import com.prorrogacao_api.model.RefreshToken;
import com.prorrogacao_api.model.User;
import com.prorrogacao_api.repository.PasswordResetTokenRepository;
import com.prorrogacao_api.repository.RefreshTokenRepository;
import com.prorrogacao_api.repository.UserRepository;
import com.prorrogacao_api.security.JwtService;
import jakarta.annotation.PostConstruct;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private static final int VERIFICATION_CODE_VALIDITY_MINUTES = 15;
    private static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
    private static final Duration LOGIN_LOCK_DURATION = Duration.ofMinutes(15);
    private static final int PASSWORD_RESET_CODE_VALIDITY_MINUTES = 15;
    private static final int MAX_PASSWORD_RESET_RESEND_ATTEMPTS = 5;
    private static final Duration PASSWORD_RESET_BLOCK_DURATION = Duration.ofMinutes(30);
    private static final Duration PASSWORD_RESET_TOKEN_VALIDITY = Duration.ofMinutes(15);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${jwt.refresh-token-expiration-days}")
    private long refreshTokenExpirationDays;

    private String dummyPasswordHash;

    @PostConstruct
    void init() {
        dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    public MessageResponse register(RegisterRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(existing -> {
            throw new DuplicateEmailException("E-mail já cadastrado.");
        });

        String verificationCode = generateVerificationCode();
        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .emailVerified(false)
                .verificationCode(verificationCode)
                .verificationCodeExpiresAt(LocalDateTime.now().plusMinutes(VERIFICATION_CODE_VALIDITY_MINUTES))
                .acceptedTerms(request.acceptedTerms())
                .build();

        User savedUser = userRepository.save(user);
        emailService.sendVerificationCode(savedUser.getName(), savedUser.getEmail(), verificationCode);

        return new MessageResponse("Cadastro realizado. Verifique seu e-mail para confirmar a conta.");
    }

    public MessageResponse verifyEmail(VerifyEmailRequest request) {
        User user = findByEmailOrThrow(request.email());

        boolean codeMatches = request.code().equals(user.getVerificationCode());
        boolean codeExpired = user.getVerificationCodeExpiresAt() == null
                || user.getVerificationCodeExpiresAt().isBefore(LocalDateTime.now());

        if (!codeMatches || codeExpired) {
            throw new InvalidVerificationCodeException("Código inválido ou expirado.");
        }

        user.setEmailVerified(true);
        user.setVerificationCode(null);
        user.setVerificationCodeExpiresAt(null);
        userRepository.save(user);

        return new MessageResponse("E-mail verificado com sucesso.");
    }

    public MessageResponse resendCode(ResendCodeRequest request) {
        User user = findByEmailOrThrow(request.email());

        if (user.isEmailVerified()) {
            throw new EmailAlreadyVerifiedException("E-mail já verificado.");
        }

        String verificationCode = generateVerificationCode();
        user.setVerificationCode(verificationCode);
        user.setVerificationCodeExpiresAt(LocalDateTime.now().plusMinutes(VERIFICATION_CODE_VALIDITY_MINUTES));
        userRepository.save(user);

        emailService.sendVerificationCode(user.getName(), user.getEmail(), verificationCode);

        return new MessageResponse("Código reenviado. Verifique seu e-mail.");
    }

    @Transactional(noRollbackFor = {InvalidCredentialsException.class, EmailNotVerifiedException.class})
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email()).orElse(null);

        if (user == null) {
            passwordEncoder.matches(request.password(), dummyPasswordHash);
            throw new InvalidCredentialsException("E-mail ou senha inválidos.");
        }

        if (isAccountLocked(user)) {
            throw new InvalidCredentialsException("E-mail ou senha inválidos.");
        }

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            registerFailedLoginAttempt(user);
            throw new InvalidCredentialsException("E-mail ou senha inválidos.");
        }

        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException("Verifique seu e-mail antes de fazer login.");
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        return issueTokens(user);
    }

    public LoginResponse refreshToken(String requestRefreshToken) {
        RefreshToken existingToken = refreshTokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new TokenRefreshException("Refresh token inválido."));

        if (existingToken.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(existingToken);
            throw new TokenRefreshException("Refresh token expirado. Faça login novamente.");
        }

        User user = existingToken.getUser();
        refreshTokenRepository.delete(existingToken);

        return issueTokens(user);
    }

    // As respostas de forgot-password/resend-code são sempre a mesma mensagem
    // genérica, independente de o e-mail existir, estar bloqueado, ou o envio
    // realmente ter acontecido — evita enumeration attack (descobrir e-mails
    // cadastrados só de observar a resposta desse endpoint público).
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            if (!isPasswordResetBlocked(user)) {
                user.setPasswordResetAttempts(0);
                user.setPasswordResetBlockedUntil(null);
                sendPasswordResetCode(user);
            }
        });
        return new MessageResponse("Se o e-mail existir, enviamos um código de redefinição de senha.");
    }

    public MessageResponse resendForgotPasswordCode(ForgotPasswordRequest request) {
        userRepository.findByEmail(request.email()).ifPresent(user -> {
            if (isPasswordResetBlocked(user)) {
                return;
            }

            int attempts = user.getPasswordResetAttempts() + 1;
            if (attempts > MAX_PASSWORD_RESET_RESEND_ATTEMPTS) {
                user.setPasswordResetAttempts(0);
                user.setPasswordResetBlockedUntil(LocalDateTime.now().plus(PASSWORD_RESET_BLOCK_DURATION));
                userRepository.save(user);
                return;
            }

            user.setPasswordResetAttempts(attempts);
            sendPasswordResetCode(user);
        });
        return new MessageResponse("Se o e-mail existir, enviamos um novo código de redefinição de senha.");
    }

    public ResetTokenResponse verifyForgotPasswordCode(VerifyForgotPasswordCodeRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new InvalidPasswordResetCodeException("Código inválido ou expirado."));

        boolean codeMatches = request.code().equals(user.getPasswordResetCode());
        boolean codeExpired = user.getPasswordResetCodeExpiresAt() == null
                || user.getPasswordResetCodeExpiresAt().isBefore(LocalDateTime.now());

        if (!codeMatches || codeExpired) {
            throw new InvalidPasswordResetCodeException("Código inválido ou expirado.");
        }

        user.setPasswordResetCode(null);
        user.setPasswordResetCodeExpiresAt(null);
        user.setPasswordResetAttempts(0);
        user.setPasswordResetBlockedUntil(null);
        userRepository.save(user);
        passwordResetTokenRepository.deleteByUserId(user.getId());
        passwordResetTokenRepository.flush();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(Instant.now().plus(PASSWORD_RESET_TOKEN_VALIDITY))
                .build();
        passwordResetTokenRepository.save(resetToken);

        return new ResetTokenResponse(resetToken.getToken());
    }

    public MessageResponse resetPassword(ResetPasswordRequest request) {
        PasswordResetToken resetToken = passwordResetTokenRepository.findByToken(request.resetToken())
                .orElseThrow(() -> new InvalidPasswordResetTokenException("Token de redefinição inválido ou expirado."));

        if (resetToken.getExpiryDate().isBefore(Instant.now())) {
            passwordResetTokenRepository.delete(resetToken);
            throw new InvalidPasswordResetTokenException("Token de redefinição inválido ou expirado.");
        }

        User user = resetToken.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);

        passwordResetTokenRepository.delete(resetToken);
        // Redefinir a senha derruba todas as sessões ativas (todos os devices) —
        // diferente do refresh normal, que só rotaciona o token usado.
        refreshTokenRepository.deleteByUserId(user.getId());

        return new MessageResponse("Senha redefinida com sucesso.");
    }

    private boolean isPasswordResetBlocked(User user) {
        return user.getPasswordResetBlockedUntil() != null
                && user.getPasswordResetBlockedUntil().isAfter(LocalDateTime.now());
    }

    private void sendPasswordResetCode(User user) {
        String code = generateVerificationCode();
        user.setPasswordResetCode(code);
        user.setPasswordResetCodeExpiresAt(LocalDateTime.now().plusMinutes(PASSWORD_RESET_CODE_VALIDITY_MINUTES));
        userRepository.save(user);
        emailService.sendPasswordResetCode(user.getName(), user.getEmail(), code);
    }

    private boolean isAccountLocked(User user) {
        return user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now());
    }

    private void registerFailedLoginAttempt(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= MAX_FAILED_LOGIN_ATTEMPTS) {
            user.setLockedUntil(LocalDateTime.now().plus(LOGIN_LOCK_DURATION));
            user.setFailedLoginAttempts(0);
            emailService.sendAccountLockedWarning(user.getName(), user.getEmail());
        }

        userRepository.save(user);
    }

    private LoginResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(user)
                .expiryDate(Instant.now().plus(Duration.ofDays(refreshTokenExpirationDays)))
                .build();
        refreshTokenRepository.save(refreshToken);

        return new LoginResponse(accessToken, refreshToken.getToken(), false);
    }

    private User findByEmailOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado."));
    }

    private String generateVerificationCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }
}
