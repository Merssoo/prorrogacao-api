package com.prorrogacao_api.service;

import com.prorrogacao_api.dto.CreateGameRequest;
import com.prorrogacao_api.dto.GameResponse;
import com.prorrogacao_api.exception.GameNotFoundException;
import com.prorrogacao_api.exception.InvalidGameRequestException;
import com.prorrogacao_api.exception.TeamNotFoundException;
import com.prorrogacao_api.model.Game;
import com.prorrogacao_api.model.GameSeries;
import com.prorrogacao_api.model.Team;
import com.prorrogacao_api.model.enums.GameType;
import com.prorrogacao_api.repository.GameRepository;
import com.prorrogacao_api.repository.GameSeriesRepository;
import com.prorrogacao_api.repository.TeamRepository;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class GameService {

    private final GameRepository gameRepository;
    private final GameSeriesRepository gameSeriesRepository;
    private final TeamRepository teamRepository;

    public GameResponse createGame(Long teamId, CreateGameRequest request) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException("Time não encontrado."));

        if (!request.endDateTime().isAfter(request.dateTime())) {
            throw new InvalidGameRequestException("Horário de término precisa ser depois do horário de início.");
        }

        Game game;
        if (request.type() == GameType.EXTERNAL) {
            if (request.opponentName() == null || request.opponentName().isBlank()) {
                throw new InvalidGameRequestException("Nome do time adversário é obrigatório.");
            }
            game = Game.builder()
                    .team(team)
                    .type(GameType.EXTERNAL)
                    .dateTime(request.dateTime())
                    .endTime(request.endDateTime())
                    .venue(request.venue())
                    .spots(request.spots())
                    .opponentName(request.opponentName())
                    .build();
        } else {
            validateInternalSides(request);
            if (request.recurring()) {
                GameSeries series = gameSeriesRepository.save(GameSeries.builder()
                        .team(team)
                        .dayOfWeek(request.dateTime().getDayOfWeek())
                        .time(request.dateTime().toLocalTime())
                        .endTime(request.endDateTime().toLocalTime())
                        .venue(request.venue())
                        .spots(request.spots())
                        .homeSideName(request.homeSideName())
                        .homeSideColor(request.homeSideColor())
                        .awaySideName(request.awaySideName())
                        .awaySideColor(request.awaySideColor())
                        .active(true)
                        .build());
                game = Game.builder()
                        .team(team)
                        .series(series)
                        .type(GameType.INTERNAL)
                        .dateTime(request.dateTime())
                        .endTime(request.endDateTime())
                        .venue(series.getVenue())
                        .spots(series.getSpots())
                        .homeSideName(series.getHomeSideName())
                        .homeSideColor(series.getHomeSideColor())
                        .awaySideName(series.getAwaySideName())
                        .awaySideColor(series.getAwaySideColor())
                        .build();
            } else {
                game = Game.builder()
                        .team(team)
                        .type(GameType.INTERNAL)
                        .dateTime(request.dateTime())
                        .endTime(request.endDateTime())
                        .venue(request.venue())
                        .spots(request.spots())
                        .homeSideName(request.homeSideName())
                        .homeSideColor(request.homeSideColor())
                        .awaySideName(request.awaySideName())
                        .awaySideColor(request.awaySideColor())
                        .build();
            }
        }

        return toResponse(gameRepository.save(game));
    }

    public GameResponse getNextGame(Long teamId) {
        LocalDateTime now = LocalDateTime.now();

        for (GameSeries series : gameSeriesRepository.findByTeamIdAndActiveTrue(teamId)) {
            if (!gameRepository.existsBySeriesIdAndDateTimeGreaterThanEqual(series.getId(), now)) {
                gameRepository.save(buildOccurrence(series, now));
            }
        }

        return gameRepository.findFirstByTeamIdAndDateTimeGreaterThanEqualOrderByDateTimeAsc(teamId, now)
                .map(this::toResponse)
                .orElseThrow(() -> new GameNotFoundException("Nenhum jogo agendado."));
    }

    @Transactional(readOnly = true)
    public List<GameResponse> listUpcomingGames(Long teamId) {
        return gameRepository.findByTeamIdAndDateTimeGreaterThanEqualOrderByDateTimeAsc(teamId, LocalDateTime.now())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Game buildOccurrence(GameSeries series, LocalDateTime now) {
        LocalDateTime start = nextOccurrence(series, now);
        LocalDateTime end = LocalDateTime.of(start.toLocalDate(), series.getEndTime());
        if (!end.isAfter(start)) {
            end = end.plusDays(1);
        }
        return Game.builder()
                .team(series.getTeam())
                .series(series)
                .type(GameType.INTERNAL)
                .dateTime(start)
                .endTime(end)
                .venue(series.getVenue())
                .spots(series.getSpots())
                .homeSideName(series.getHomeSideName())
                .homeSideColor(series.getHomeSideColor())
                .awaySideName(series.getAwaySideName())
                .awaySideColor(series.getAwaySideColor())
                .build();
    }

    private LocalDateTime nextOccurrence(GameSeries series, LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        DayOfWeek targetDay = series.getDayOfWeek();
        int daysUntil = (targetDay.getValue() - today.getDayOfWeek().getValue() + 7) % 7;
        LocalDateTime candidate = LocalDateTime.of(today.plusDays(daysUntil), series.getTime());
        if (candidate.isBefore(now)) {
            candidate = candidate.plusDays(7);
        }
        return candidate;
    }

    private void validateInternalSides(CreateGameRequest request) {
        if (isBlank(request.homeSideName()) || isBlank(request.homeSideColor())
                || isBlank(request.awaySideName()) || isBlank(request.awaySideColor())) {
            throw new InvalidGameRequestException("Nome e cor dos dois lados são obrigatórios pra jogo interno.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private GameResponse toResponse(Game game) {
        return new GameResponse(
                game.getId(),
                game.getSeries() != null ? game.getSeries().getId() : null,
                game.getType(),
                game.getStatus(),
                game.getDateTime(),
                game.getEndTime(),
                game.getVenue(),
                game.getSpots(),
                game.getOpponentName(),
                game.getHomeSideName(),
                game.getHomeSideColor(),
                game.getAwaySideName(),
                game.getAwaySideColor()
        );
    }
}
