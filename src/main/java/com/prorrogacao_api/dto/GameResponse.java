package com.prorrogacao_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.prorrogacao_api.model.enums.GameStatus;
import com.prorrogacao_api.model.enums.GameType;
import java.time.LocalDateTime;

public record GameResponse(
        Long id,
        Long seriesId,
        GameType type,
        GameStatus status,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime dateTime,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime endDateTime,
        String venue,
        Integer spots,
        String opponentName,
        String homeSideName,
        String homeSideColor,
        String awaySideName,
        String awaySideColor
) {
}
