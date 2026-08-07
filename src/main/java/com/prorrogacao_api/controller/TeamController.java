package com.prorrogacao_api.controller;

import com.prorrogacao_api.dto.ApproveMembershipRequest;
import com.prorrogacao_api.dto.CreateTeamRequest;
import com.prorrogacao_api.dto.MembershipRequestResponse;
import com.prorrogacao_api.dto.MessageResponse;
import com.prorrogacao_api.dto.PhotoUploadUrlRequest;
import com.prorrogacao_api.dto.PhotoUploadUrlResponse;
import com.prorrogacao_api.dto.SquadResponse;
import com.prorrogacao_api.dto.TeamMembershipResponse;
import com.prorrogacao_api.dto.TeamSearchPageResponse;
import com.prorrogacao_api.dto.UpdateMembershipRoleRequest;
import com.prorrogacao_api.dto.UpdateMembershipTypeRequest;
import com.prorrogacao_api.security.ActiveTeamContext;
import com.prorrogacao_api.security.AuthenticatedUser;
import com.prorrogacao_api.security.RequireActiveTeam;
import com.prorrogacao_api.service.TeamService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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

    @GetMapping("/membership-requests")
    @RequireActiveTeam
    @PreAuthorize("@activeTeamContext.isPresident()")
    public List<MembershipRequestResponse> getMembershipRequests() {
        return teamService.getMembershipRequests(activeTeamContext.getTeamId());
    }

    @PostMapping("/membership-requests/{membershipId}/approve")
    @RequireActiveTeam
    @PreAuthorize("@activeTeamContext.isPresident()")
    public MessageResponse approveMembershipRequest(@PathVariable Long membershipId,
                                                     @Valid @RequestBody ApproveMembershipRequest request) {
        return teamService.approveMembership(activeTeamContext.getTeamId(), membershipId, request.type());
    }

    @PatchMapping("/squad/{userId}/type")
    @RequireActiveTeam
    @PreAuthorize("@activeTeamContext.isPresident()")
    public MessageResponse updateMemberType(@PathVariable Long userId,
                                             @Valid @RequestBody UpdateMembershipTypeRequest request) {
        return teamService.updateMemberType(activeTeamContext.getTeamId(), userId, request);
    }

    @PatchMapping("/squad/{userId}/role")
    @RequireActiveTeam
    @PreAuthorize("@activeTeamContext.isPresident()")
    public MessageResponse updateMemberRole(@PathVariable Long userId,
                                             @Valid @RequestBody UpdateMembershipRoleRequest request) {
        return teamService.updateMemberRole(activeTeamContext.getTeamId(), userId, request);
    }

    @PostMapping("/squad/{userId}/remove")
    @RequireActiveTeam
    @PreAuthorize("@activeTeamContext.isPresident()")
    public MessageResponse removeMember(@PathVariable Long userId) {
        return teamService.removeMember(activeTeamContext.getTeamId(), userId);
    }

    @PostMapping("/squad/{userId}/transfer-presidency")
    @RequireActiveTeam
    @PreAuthorize("@activeTeamContext.isPresident()")
    public MessageResponse transferPresidency(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                               @PathVariable Long userId) {
        return teamService.transferPresidency(activeTeamContext.getTeamId(), userId, authenticatedUser.id());
    }
}
