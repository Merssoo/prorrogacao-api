package com.prorrogacao_api.dto;

import java.util.List;

public record SquadResponse(
        List<SquadMemberResponse> subscribers,
        List<SquadMemberResponse> casuals
) {
}
