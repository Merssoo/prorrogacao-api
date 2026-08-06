package com.prorrogacao_api.dto;

import com.prorrogacao_api.model.enums.CrestShape;
import com.prorrogacao_api.model.enums.MembershipStatus;

public record TeamSearchResult(
        Long teamId,
        String teamName,
        String crestUrl,
        CrestShape crestShape,
        String city,
        String homeField,
        long memberCount,
        MembershipStatus myMembershipStatus
) {
}
