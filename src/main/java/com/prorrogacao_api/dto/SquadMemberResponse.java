package com.prorrogacao_api.dto;

import com.prorrogacao_api.model.enums.DominantFoot;
import com.prorrogacao_api.model.enums.MembershipType;
import com.prorrogacao_api.model.enums.Position;
import com.prorrogacao_api.model.enums.Role;

public record SquadMemberResponse(
        Long userId,
        String nickname,
        String photoUrl,
        Position position,
        Position secondaryPosition,
        DominantFoot dominantFoot,
        Integer jerseyNumber,
        Role role,
        MembershipType type,
        Integer attackRating,
        Integer defenseRating,
        Integer physicalRating,
        Integer skillRating
) {
}
