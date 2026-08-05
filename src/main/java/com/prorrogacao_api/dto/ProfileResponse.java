package com.prorrogacao_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.prorrogacao_api.model.enums.DominantFoot;
import com.prorrogacao_api.model.enums.Position;
import java.time.LocalDate;

public record ProfileResponse(
        String nickname,
        Position position,
        Position secondaryPosition,
        DominantFoot dominantFoot,
        String photoUrl,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate birthDate,
        Integer preferredJerseyNumber,
        Integer attackRating,
        Integer defenseRating,
        Integer physicalRating,
        Integer skillRating
) {
}
