package com.prorrogacao_api.dto;

import com.prorrogacao_api.model.enums.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateMembershipRoleRequest(
        @NotNull(message = "Papel é obrigatório.") Role role
) {
}
