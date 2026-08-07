package com.prorrogacao_api.service;

import com.prorrogacao_api.dto.CreateTeamRequest;
import com.prorrogacao_api.dto.MembershipRequestResponse;
import com.prorrogacao_api.dto.MessageResponse;
import com.prorrogacao_api.dto.PhotoUploadUrlRequest;
import com.prorrogacao_api.dto.PhotoUploadUrlResponse;
import com.prorrogacao_api.dto.SquadMemberResponse;
import com.prorrogacao_api.dto.SquadResponse;
import com.prorrogacao_api.dto.TeamMembershipResponse;
import com.prorrogacao_api.dto.TeamSearchPageResponse;
import com.prorrogacao_api.dto.TeamSearchResult;
import com.prorrogacao_api.dto.UpdateMembershipRoleRequest;
import com.prorrogacao_api.dto.UpdateMembershipTypeRequest;
import com.prorrogacao_api.exception.DuplicateMembershipRequestException;
import com.prorrogacao_api.exception.InvalidFileException;
import com.prorrogacao_api.exception.InvalidMembershipActionException;
import com.prorrogacao_api.exception.MembershipRequestNotFoundException;
import com.prorrogacao_api.exception.SquadMemberNotFoundException;
import com.prorrogacao_api.exception.TeamNotFoundException;
import com.prorrogacao_api.exception.UserNotFoundException;
import com.prorrogacao_api.model.Membership;
import com.prorrogacao_api.model.Profile;
import com.prorrogacao_api.model.Team;
import com.prorrogacao_api.model.User;
import com.prorrogacao_api.model.enums.MembershipStatus;
import com.prorrogacao_api.model.enums.MembershipType;
import com.prorrogacao_api.model.enums.Role;
import com.prorrogacao_api.repository.MembershipRepository;
import com.prorrogacao_api.repository.ProfileRepository;
import com.prorrogacao_api.repository.TeamMemberCount;
import com.prorrogacao_api.repository.TeamRepository;
import com.prorrogacao_api.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TeamService {

    private static final long MAX_PHOTO_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_PHOTO_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final String CREST_PHOTO_FOLDER = "teams";

    private final TeamRepository teamRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final StorageService storageService;

    public TeamMembershipResponse createTeam(Long userId, CreateTeamRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado."));

        Team team = teamRepository.save(Team.builder()
                .name(request.name())
                .crestUrl(request.crestUrl())
                .crestShape(request.crestShape())
                .foundationDate(request.foundationDate())
                .city(request.city())
                .description(request.description())
                .homeField(request.homeField())
                .build());

        Membership membership = membershipRepository.save(Membership.builder()
                .team(team)
                .user(user)
                .role(Role.PRESIDENT)
                .type(MembershipType.SUBSCRIBER)
                .status(MembershipStatus.ACTIVE)
                .build());

        return toResponse(membership);
    }

    @Transactional(readOnly = true)
    public List<TeamMembershipResponse> getMyMemberships(Long userId) {
        return membershipRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public PhotoUploadUrlResponse requestPhotoUploadUrl(Long userId, PhotoUploadUrlRequest request) {
        if (!ALLOWED_PHOTO_CONTENT_TYPES.contains(request.contentType())) {
            throw new InvalidFileException("Tipo de arquivo não suportado. Envie uma imagem JPEG, PNG ou WEBP.");
        }
        if (request.fileSize() > MAX_PHOTO_SIZE_BYTES) {
            throw new InvalidFileException("Arquivo muito grande. O limite é de 5MB.");
        }

        String key = storageService.buildObjectKey(CREST_PHOTO_FOLDER, "user-" + userId, request.fileName());
        String uploadUrl = storageService.generatePresignedUploadUrl(key, request.contentType());
        String photoUrl = storageService.getPublicUrl(key);

        return new PhotoUploadUrlResponse(uploadUrl, photoUrl);
    }

    @Transactional(readOnly = true)
    public TeamSearchPageResponse searchTeams(Long userId, String query, int page, int size) {
        if (query == null || query.isBlank()) {
            return new TeamSearchPageResponse(List.of(), page, size, 0, false);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        Page<Team> teamsPage = teamRepository
                .findByNameContainingIgnoreCaseOrCityContainingIgnoreCaseOrHomeFieldContainingIgnoreCase(
                        query, query, query, pageable);

        List<Team> teams = teamsPage.getContent();
        List<Long> teamIds = teams.stream().map(Team::getId).toList();

        Map<Long, Long> memberCounts = teamIds.isEmpty()
                ? Map.of()
                : membershipRepository.countByTeamIdInAndStatus(teamIds, MembershipStatus.ACTIVE).stream()
                        .collect(Collectors.toMap(TeamMemberCount::getTeamId, TeamMemberCount::getCount));

        Map<Long, MembershipStatus> myStatusByTeam = membershipRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(m -> m.getTeam().getId(), Membership::getStatus));

        List<TeamSearchResult> content = teams.stream()
                .map(team -> new TeamSearchResult(
                        team.getId(),
                        team.getName(),
                        team.getCrestUrl(),
                        team.getCrestShape(),
                        team.getCity(),
                        team.getHomeField(),
                        memberCounts.getOrDefault(team.getId(), 0L),
                        myStatusByTeam.get(team.getId())
                ))
                .toList();

        return new TeamSearchPageResponse(content, page, size, teamsPage.getTotalElements(), teamsPage.hasNext());
    }

    public TeamMembershipResponse requestToJoin(Long userId, Long teamId) {
        if (membershipRepository.existsByUserIdAndTeamId(userId, teamId)) {
            throw new DuplicateMembershipRequestException("Você já tem um vínculo com esse time.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado."));
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException("Time não encontrado."));

        Membership membership = membershipRepository.save(Membership.builder()
                .team(team)
                .user(user)
                .role(Role.PLAYER)
                .status(MembershipStatus.PENDING)
                .build());

        return toResponse(membership);
    }

    @Transactional(readOnly = true)
    public SquadResponse getSquad(Long teamId) {
        List<Membership> activeMemberships = membershipRepository.findByTeamIdAndStatus(teamId, MembershipStatus.ACTIVE);

        List<Long> userIds = activeMemberships.stream().map(m -> m.getUser().getId()).toList();
        Map<Long, Profile> profilesByUserId = profileRepository.findByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(profile -> profile.getUser().getId(), profile -> profile));

        List<SquadMemberResponse> subscribers = new ArrayList<>();
        List<SquadMemberResponse> casuals = new ArrayList<>();
        for (Membership membership : activeMemberships) {
            SquadMemberResponse member = toSquadMemberResponse(membership, profilesByUserId.get(membership.getUser().getId()));
            if (membership.getType() == MembershipType.SUBSCRIBER) {
                subscribers.add(member);
            } else {
                casuals.add(member);
            }
        }
        return new SquadResponse(subscribers, casuals);
    }

    private SquadMemberResponse toSquadMemberResponse(Membership membership, Profile profile) {
        return new SquadMemberResponse(
                membership.getUser().getId(),
                profile != null ? profile.getNickname() : membership.getUser().getName(),
                profile != null ? profile.getPhotoUrl() : null,
                profile != null ? profile.getPosition() : null,
                profile != null ? profile.getSecondaryPosition() : null,
                profile != null ? profile.getDominantFoot() : null,
                profile != null ? profile.getPreferredJerseyNumber() : null,
                membership.getRole(),
                membership.getType(),
                profile != null ? profile.getAttackRating() : null,
                profile != null ? profile.getDefenseRating() : null,
                profile != null ? profile.getPhysicalRating() : null,
                profile != null ? profile.getSkillRating() : null
        );
    }

    @Transactional(readOnly = true)
    public List<MembershipRequestResponse> getMembershipRequests(Long teamId) {
        List<Membership> pending = membershipRepository.findByTeamIdAndStatus(teamId, MembershipStatus.PENDING);

        List<Long> userIds = pending.stream().map(m -> m.getUser().getId()).toList();
        Map<Long, Profile> profilesByUserId = profileRepository.findByUserIdIn(userIds).stream()
                .collect(Collectors.toMap(profile -> profile.getUser().getId(), profile -> profile));

        return pending.stream()
                .map(membership -> toMembershipRequestResponse(membership, profilesByUserId.get(membership.getUser().getId())))
                .toList();
    }

    public MessageResponse approveMembership(Long teamId, Long membershipId, MembershipType type) {
        Membership membership = membershipRepository
                .findByIdAndTeamIdAndStatus(membershipId, teamId, MembershipStatus.PENDING)
                .orElseThrow(() -> new MembershipRequestNotFoundException("Pedido de entrada não encontrado."));

        membership.setStatus(MembershipStatus.ACTIVE);
        membership.setType(type);
        membershipRepository.save(membership);

        return new MessageResponse("Pedido aprovado.");
    }

    public MessageResponse updateMemberType(Long teamId, Long userId, UpdateMembershipTypeRequest request) {
        Membership membership = findActiveMembership(teamId, userId);
        if (membership.getRole() == Role.PRESIDENT) {
            throw new InvalidMembershipActionException("O presidente é sempre mensalista. Transfira a presidência antes de trocar esse vínculo.");
        }
        if (request.type() == MembershipType.CASUAL && membership.getRole() != Role.PLAYER) {
            throw new InvalidMembershipActionException(
                    "Papéis de gestão são exclusivos de mensalistas. Troque o papel pra Jogador antes de tornar esse membro avulso.");
        }
        membership.setType(request.type());
        membershipRepository.save(membership);
        return new MessageResponse("Tipo de vínculo atualizado.");
    }

    public MessageResponse updateMemberRole(Long teamId, Long userId, UpdateMembershipRoleRequest request) {
        if (request.role() == Role.PRESIDENT) {
            throw new InvalidMembershipActionException("Use a transferência de presidência pra tornar alguém presidente.");
        }
        Membership membership = findActiveMembership(teamId, userId);
        if (membership.getRole() == Role.PRESIDENT) {
            throw new InvalidMembershipActionException("Transfira a presidência antes de trocar esse papel.");
        }
        if (request.role() != Role.PLAYER && membership.getType() != MembershipType.SUBSCRIBER) {
            throw new InvalidMembershipActionException("Papéis de gestão são exclusivos de mensalistas.");
        }
        membership.setRole(request.role());
        membershipRepository.save(membership);
        return new MessageResponse("Papel atualizado.");
    }

    public MessageResponse removeMember(Long teamId, Long userId) {
        Membership membership = findActiveMembership(teamId, userId);
        if (membership.getRole() == Role.PRESIDENT) {
            throw new InvalidMembershipActionException("Transfira a presidência antes de remover o presidente do time.");
        }
        membership.setStatus(MembershipStatus.INACTIVE);
        membershipRepository.save(membership);
        return new MessageResponse("Removido do time.");
    }

    public MessageResponse transferPresidency(Long teamId, Long newPresidentUserId, Long currentPresidentUserId) {
        Membership newPresident = findActiveMembership(teamId, newPresidentUserId);
        if (newPresident.getRole() == Role.PRESIDENT) {
            throw new InvalidMembershipActionException("Esse membro já é o presidente.");
        }
        if (newPresident.getType() != MembershipType.SUBSCRIBER) {
            throw new InvalidMembershipActionException("Papéis de gestão são exclusivos de mensalistas. Troque o vínculo dele antes de transferir a presidência.");
        }

        Membership currentPresident = findActiveMembership(teamId, currentPresidentUserId);
        currentPresident.setRole(Role.PLAYER);
        newPresident.setRole(Role.PRESIDENT);
        membershipRepository.save(currentPresident);
        membershipRepository.save(newPresident);

        return new MessageResponse("Presidência transferida.");
    }

    private Membership findActiveMembership(Long teamId, Long userId) {
        return membershipRepository.findByUserIdAndTeamIdAndStatus(userId, teamId, MembershipStatus.ACTIVE)
                .orElseThrow(() -> new SquadMemberNotFoundException("Membro não encontrado nesse time."));
    }

    private MembershipRequestResponse toMembershipRequestResponse(Membership membership, Profile profile) {
        return new MembershipRequestResponse(
                membership.getId(),
                membership.getUser().getId(),
                profile != null ? profile.getNickname() : membership.getUser().getName(),
                profile != null ? profile.getPhotoUrl() : null,
                profile != null ? profile.getPosition() : null,
                profile != null ? profile.getSecondaryPosition() : null,
                profile != null ? profile.getDominantFoot() : null,
                profile != null ? profile.getPreferredJerseyNumber() : null,
                membership.getCreatedAt(),
                profile != null ? profile.getAttackRating() : null,
                profile != null ? profile.getDefenseRating() : null,
                profile != null ? profile.getPhysicalRating() : null,
                profile != null ? profile.getSkillRating() : null
        );
    }

    private TeamMembershipResponse toResponse(Membership membership) {
        Team team = membership.getTeam();
        return new TeamMembershipResponse(
                team.getId(),
                team.getName(),
                team.getCrestUrl(),
                team.getCrestShape(),
                team.getFoundationDate(),
                team.getCity(),
                team.getDescription(),
                team.getHomeField(),
                membership.getStatus(),
                membership.getType(),
                membership.getRole()
        );
    }
}
