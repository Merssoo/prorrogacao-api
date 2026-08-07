package com.prorrogacao_api.dto;

import com.prorrogacao_api.model.enums.MembershipType;
import jakarta.validation.constraints.NotNull;

public record ApproveMembershipRequest(
        @NotNull(message = "Tipo de vínculo é obrigatório.") MembershipType type
) {
}
