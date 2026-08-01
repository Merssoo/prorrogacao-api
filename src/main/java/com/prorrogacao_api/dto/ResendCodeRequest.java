package com.prorrogacao_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResendCodeRequest(
        @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email
) {
}
