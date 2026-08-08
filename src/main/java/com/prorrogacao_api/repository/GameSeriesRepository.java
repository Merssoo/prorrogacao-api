package com.prorrogacao_api.repository;

import com.prorrogacao_api.model.GameSeries;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GameSeriesRepository extends JpaRepository<GameSeries, Long> {

    List<GameSeries> findByTeamIdAndActiveTrue(Long teamId);
}
