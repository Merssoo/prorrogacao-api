package com.prorrogacao_api.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.prorrogacao_api.model.enums.CrestShape;
import com.prorrogacao_api.model.enums.MembershipStatus;
import com.prorrogacao_api.model.enums.MembershipType;
import com.prorrogacao_api.model.enums.Role;
import java.time.LocalDate;

public record TeamMembershipResponse(
        Long teamId,
        String teamName,
        String crestUrl,
        CrestShape crestShape,
        @JsonFormat(pattern = "dd/MM/yyyy") LocalDate foundationDate,
        String city,
        String description,
        String homeField,
        MembershipStatus status,
        MembershipType type,
        Role role
) {
}
