package com.prorrogacao_api.dto;

import com.prorrogacao_api.model.enums.DominantFoot;
import com.prorrogacao_api.model.enums.Position;
import java.time.LocalDateTime;

public record MembershipRequestResponse(
        Long membershipId,
        Long userId,
        String nickname,
        String photoUrl,
        Position position,
        Position secondaryPosition,
        DominantFoot dominantFoot,
        Integer jerseyNumber,
        LocalDateTime requestedAt,
        Integer attackRating,
        Integer defenseRating,
        Integer physicalRating,
        Integer skillRating
) {
}
