package com.prorrogacao_api.repository;

import com.prorrogacao_api.model.Team;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {

    Page<Team> findByNameContainingIgnoreCaseOrCityContainingIgnoreCaseOrHomeFieldContainingIgnoreCase(
            String name, String city, String homeField, Pageable pageable);
}
