package com.prorrogacao_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank(message = "Token de redefinição é obrigatório.") String resetToken,
        @NotBlank(message = "Senha é obrigatória.")
        @Size(min = 8, message = "Senha deve ter ao menos 8 caracteres.") String newPassword
) {
}
