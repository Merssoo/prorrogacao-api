package com.prorrogacao_api.dto;

public record LoginResponse(String accessToken, String refreshToken, boolean profileCreated) {
}
