package com.prorrogacao_api.repository;

import com.prorrogacao_api.model.Game;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameRepository extends JpaRepository<Game, Long> {

    Optional<Game> findFirstByTeamIdAndDateTimeGreaterThanEqualOrderByDateTimeAsc(Long teamId, LocalDateTime now);

    List<Game> findByTeamIdAndDateTimeGreaterThanEqualOrderByDateTimeAsc(Long teamId, LocalDateTime now);

    boolean existsBySeriesIdAndDateTimeGreaterThanEqual(Long seriesId, LocalDateTime now);
}
