package com.prorrogacao_api.controller;

import com.prorrogacao_api.dto.CreateTeamRequest;
import com.prorrogacao_api.dto.PhotoUploadUrlRequest;
import com.prorrogacao_api.dto.PhotoUploadUrlResponse;
import com.prorrogacao_api.dto.SquadResponse;
import com.prorrogacao_api.dto.TeamMembershipResponse;
import com.prorrogacao_api.dto.TeamSearchPageResponse;
import com.prorrogacao_api.security.ActiveTeamContext;
import com.prorrogacao_api.security.AuthenticatedUser;
import com.prorrogacao_api.security.RequireActiveTeam;
import com.prorrogacao_api.service.TeamService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final ActiveTeamContext activeTeamContext;

    @PostMapping
    public TeamMembershipResponse createTeam(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                              @Valid @RequestBody CreateTeamRequest request) {
        return teamService.createTeam(authenticatedUser.id(), request);
    }

    @GetMapping("/my-memberships")
    public List<TeamMembershipResponse> getMyMemberships(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
        return teamService.getMyMemberships(authenticatedUser.id());
    }

    @PostMapping("/photo-upload-url")
    public PhotoUploadUrlResponse requestPhotoUploadUrl(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                                          @Valid @RequestBody PhotoUploadUrlRequest request) {
        return teamService.requestPhotoUploadUrl(authenticatedUser.id(), request);
    }

    @GetMapping("/search")
    public TeamSearchPageResponse searchTeams(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                               @RequestParam String query,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "15") int size) {
        return teamService.searchTeams(authenticatedUser.id(), query, page, size);
    }

    @PostMapping("/{teamId}/membership-requests")
    public TeamMembershipResponse requestToJoin(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                                 @PathVariable Long teamId) {
        return teamService.requestToJoin(authenticatedUser.id(), teamId);
    }

    @GetMapping("/squad")
    @RequireActiveTeam
    public SquadResponse getSquad() {
        return teamService.getSquad(activeTeamContext.getTeamId());
    }
}
