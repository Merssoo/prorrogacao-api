package com.prorrogacao_api.repository;

import com.prorrogacao_api.model.Profile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    Optional<Profile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    List<Profile> findByUserIdIn(List<Long> userIds);
}
