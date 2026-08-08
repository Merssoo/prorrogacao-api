package com.prorrogacao_api.controller;

import com.prorrogacao_api.dto.CreateGameRequest;
import com.prorrogacao_api.dto.GameResponse;
import com.prorrogacao_api.security.ActiveTeamContext;
import com.prorrogacao_api.security.RequireActiveTeam;
import com.prorrogacao_api.service.GameService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/teams/games")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;
    private final ActiveTeamContext activeTeamContext;

    @PostMapping
    @RequireActiveTeam
    @PreAuthorize("@activeTeamContext.canManageGames()")
    public GameResponse createGame(@Valid @RequestBody CreateGameRequest request) {
        return gameService.createGame(activeTeamContext.getTeamId(), request);
    }

    @GetMapping("/next")
    @RequireActiveTeam
    public GameResponse getNextGame() {
        return gameService.getNextGame(activeTeamContext.getTeamId());
    }

    @GetMapping
    @RequireActiveTeam
    public List<GameResponse> listUpcomingGames() {
        return gameService.listUpcomingGames(activeTeamContext.getTeamId());
    }
}
