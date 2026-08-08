package com.prorrogacao_api.security;

import com.prorrogacao_api.model.enums.Role;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

@Component
@RequestScope
public class ActiveTeamContext {

    private Long teamId;
    private Role role;

    public void set(Long teamId, Role role) {
        this.teamId = teamId;
        this.role = role;
    }

    public Long getTeamId() {
        return teamId;
    }

    public Role getRole() {
        return role;
    }

    public boolean hasRole(Role expected) {
        return role == expected;
    }

    public boolean isPresident() {
        return role == Role.PRESIDENT;
    }

    public boolean canManageGames() {
        return role == Role.PRESIDENT || role == Role.FOOTBALL_DIRECTOR;
    }
}
