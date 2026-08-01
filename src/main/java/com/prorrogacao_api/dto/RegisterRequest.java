package com.prorrogacao_api.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Nome é obrigatório.") @Size(max = 150, message = "Nome muito longo.") String name,
        @NotBlank(message = "E-mail é obrigatório.") @Email(message = "E-mail inválido.") String email,
        @NotBlank(message = "Senha é obrigatória.")
        @Size(min = 8, message = "Senha deve ter ao menos 8 caracteres.") String password,
        @AssertTrue(message = "É necessário aceitar os termos de uso.") boolean acceptedTerms
) {
}
