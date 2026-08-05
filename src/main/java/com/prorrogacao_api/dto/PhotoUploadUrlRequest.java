package com.prorrogacao_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PhotoUploadUrlRequest(
        @NotBlank(message = "Nome do arquivo é obrigatório.") String fileName,
        @NotNull(message = "Tamanho do arquivo é obrigatório.") @Positive(message = "Tamanho do arquivo inválido.") Long fileSize,
        @NotBlank(message = "Tipo do arquivo é obrigatório.") String contentType
) {
}
