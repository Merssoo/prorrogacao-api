package com.prorrogacao_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.prorrogacao_api.model.enums.GameType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record CreateGameRequest(
        @NotNull(message = "Tipo do jogo é obrigatório.") GameType type,
        @NotBlank(message = "Local é obrigatório.") String venue,
        @NotNull(message = "Data e hora de início são obrigatórias.")
        @Future(message = "Data e hora precisam estar no futuro.")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime dateTime,
        @NotNull(message = "Data e hora de término são obrigatórias.")
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endDateTime,
        @NotNull(message = "Vagas são obrigatórias.") @Positive(message = "Vagas precisam ser maior que zero.") Integer spots,
        boolean recurring,
        String opponentName,
        String homeSideName,
        String homeSideColor,
        String awaySideName,
        String awaySideColor
) {
}
