package com.prorrogacao_api.security;

import com.prorrogacao_api.exception.ActiveTeamAccessDeniedException;
import com.prorrogacao_api.exception.MissingActiveTeamException;
import com.prorrogacao_api.model.Membership;
import com.prorrogacao_api.model.enums.MembershipStatus;
import com.prorrogacao_api.repository.MembershipRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class ActiveTeamInterceptor implements HandlerInterceptor {

    public static final String ACTIVE_TEAM_HEADER = "X-Active-Team";

    private final MembershipRepository membershipRepository;
    private final ActiveTeamContext activeTeamContext;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)
                || !handlerMethod.hasMethodAnnotation(RequireActiveTeam.class)) {
            return true;
        }

        Long teamId = parseTeamId(request.getHeader(ACTIVE_TEAM_HEADER));
        AuthenticatedUser authenticatedUser =
                (AuthenticatedUser) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        Membership membership = membershipRepository
                .findByUserIdAndTeamIdAndStatus(authenticatedUser.id(), teamId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new ActiveTeamAccessDeniedException("Você não é um membro ativo desse time."));

        activeTeamContext.set(teamId, membership.getRole());
        return true;
    }

    private Long parseTeamId(String header) {
        if (header == null || header.isBlank()) {
            throw new MissingActiveTeamException("Cabeçalho X-Active-Team é obrigatório.");
        }
        try {
            return Long.valueOf(header.trim());
        } catch (NumberFormatException e) {
            throw new MissingActiveTeamException("Cabeçalho X-Active-Team inválido.");
        }
    }
}
