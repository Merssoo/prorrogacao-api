package com.prorrogacao_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.prorrogacao_api.model.enums.DominantFoot;
import com.prorrogacao_api.model.enums.Position;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ProfileRequest(
        @NotBlank(message = "Apelido é obrigatório.") @Size(max = 50, message = "Apelido muito longo.") String nickname,
        @NotNull(message = "Posição é obrigatória.") Position position,
        Position secondaryPosition,
        @NotNull(message = "Pé dominante é obrigatório.") DominantFoot dominantFoot,
        String photoUrl,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate birthDate,
        @Min(value = 1, message = "Número inválido.") @Max(value = 99, message = "Número inválido.") Integer preferredJerseyNumber,
        @Min(value = 0, message = "Nota inválida.") @Max(value = 100, message = "Nota inválida.") Integer attackRating,
        @Min(value = 0, message = "Nota inválida.") @Max(value = 100, message = "Nota inválida.") Integer defenseRating,
        @Min(value = 0, message = "Nota inválida.") @Max(value = 100, message = "Nota inválida.") Integer physicalRating,
        @Min(value = 0, message = "Nota inválida.") @Max(value = 100, message = "Nota inválida.") Integer skillRating
) {
}
