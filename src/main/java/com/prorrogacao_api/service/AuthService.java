package com.prorrogacao_api.service;

import com.prorrogacao_api.dto.MessageResponse;
import com.prorrogacao_api.dto.RegisterRequest;
import com.prorrogacao_api.dto.ResendCodeRequest;
import com.prorrogacao_api.dto.VerifyEmailRequest;
import com.prorrogacao_api.exception.DuplicateEmailException;
import com.prorrogacao_api.exception.EmailAlreadyVerifiedException;
import com.prorrogacao_api.exception.InvalidVerificationCodeException;
import com.prorrogacao_api.exception.UserNotFoundException;
import com.prorrogacao_api.model.User;
import com.prorrogacao_api.repository.UserRepository;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {

    private static final int VERIFICATION_CODE_VALIDITY_MINUTES = 15;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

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

    private User findByEmailOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado."));
    }

    private String generateVerificationCode() {
        return String.format("%06d", secureRandom.nextInt(1_000_000));
    }
}
