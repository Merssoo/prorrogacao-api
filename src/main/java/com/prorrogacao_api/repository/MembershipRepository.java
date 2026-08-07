package com.prorrogacao_api.repository;

import com.prorrogacao_api.model.Membership;
import com.prorrogacao_api.model.enums.MembershipStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    List<Membership> findByUserId(Long userId);

    boolean existsByUserIdAndTeamId(Long userId, Long teamId);

    Optional<Membership> findByUserIdAndTeamIdAndStatus(Long userId, Long teamId, MembershipStatus status);

    List<Membership> findByTeamIdAndStatus(Long teamId, MembershipStatus status);

    Optional<Membership> findByIdAndTeamIdAndStatus(Long id, Long teamId, MembershipStatus status);

    @Query("SELECT m.team.id AS teamId, COUNT(m) AS count FROM Membership m "
            + "WHERE m.team.id IN :teamIds AND m.status = :status GROUP BY m.team.id")
    List<TeamMemberCount> countByTeamIdInAndStatus(@Param("teamIds") List<Long> teamIds,
                                                     @Param("status") MembershipStatus status);
}
