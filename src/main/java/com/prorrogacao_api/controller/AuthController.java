package com.prorrogacao_api.controller;

import com.prorrogacao_api.dto.ForgotPasswordRequest;
import com.prorrogacao_api.dto.LoginRequest;
import com.prorrogacao_api.dto.LoginResponse;
import com.prorrogacao_api.dto.MessageResponse;
import com.prorrogacao_api.dto.RefreshTokenRequest;
import com.prorrogacao_api.dto.RegisterRequest;
import com.prorrogacao_api.dto.ResendCodeRequest;
import com.prorrogacao_api.dto.ResetPasswordRequest;
import com.prorrogacao_api.dto.ResetTokenResponse;
import com.prorrogacao_api.dto.VerifyEmailRequest;
import com.prorrogacao_api.dto.VerifyForgotPasswordCodeRequest;
import com.prorrogacao_api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public MessageResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/verify-email")
    public MessageResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        return authService.verifyEmail(request);
    }

    @PostMapping("/resend-code")
    public MessageResponse resendCode(@Valid @RequestBody ResendCodeRequest request) {
        return authService.resendCode(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/refresh-token")
    public LoginResponse refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refreshToken(request.refreshToken());
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/forgot-password/resend-code")
    public MessageResponse resendForgotPasswordCode(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.resendForgotPasswordCode(request);
    }

    @PostMapping("/forgot-password/verify-code")
    public ResetTokenResponse verifyForgotPasswordCode(@Valid @RequestBody VerifyForgotPasswordCodeRequest request) {
        return authService.verifyForgotPasswordCode(request);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.refreshToken());
        return new MessageResponse("Logout realizado.");
    }
}
