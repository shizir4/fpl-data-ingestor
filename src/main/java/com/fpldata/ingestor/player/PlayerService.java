package com.fpldata.ingestor.player;

import com.fpldata.ingestor.position.PositionService;
import com.fpldata.ingestor.team.TeamService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final PositionService positionService;
    private final TeamService teamService;

    public PlayerService(PlayerRepository playerRepository,
                         PositionService positionService,
                         TeamService teamService) {
        this.playerRepository = playerRepository;
        this.positionService = positionService;
        this.teamService = teamService;
    }

    public Page<PlayerView> findPlayers(int page, int size) {
        validatePaging(page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by("totalPoints").descending().and(Sort.by("id")));
        Page<Player> players = playerRepository.findAll(pageable);
        List<PlayerView> playerViews = toResponseList(players.getContent());
        return new PageImpl<>(playerViews, pageable, players.getTotalElements());
    }

    public Page<PlayerView> findPlayersByPosition(String position, int page, int size) {
        validatePaging(page, size);
        int positionId = positionService.getPositionId(position);

        Pageable pageable = PageRequest.of(page, size, Sort.by("totalPoints").descending().and(Sort.by("id")));

        Page<Player> playersByPosition = playerRepository.findPlayersByPositionId(positionId, pageable);
        List<PlayerView> playerViews = toResponseList(playersByPosition.getContent());

        return new PageImpl<>(playerViews, pageable, playersByPosition.getTotalElements());
    }

    public List<PlayerView> toResponseList(List<Player> players) {
        List<PlayerView> playerViews = new ArrayList<>();
        for (Player player : players) {
            PlayerView view = new PlayerView(
                    player.getId(),
                    player.getFirstName(),
                    player.getSecondName(),
                    player.getWebName(),
                    player.getTeamId(),
                    teamService.getTeamNameById(player.getTeamId()),
                    player.getPositionId(),
                    positionService.getPositionNameById(player.getPositionId()),
                    player.getStatus(),
                    player.getNews(),
                    formatPlayerCost(player.getNowCost()),
                    player.getForm(),
                    player.getSelectedByPercent(),
                    player.getPointsPerGame(),
                    player.getTotalPoints(),
                    player.getEventPoints(),
                    player.getMinutes(),
                    player.getGoalsScored(),
                    player.getAssists(),
                    player.getCleanSheets(),
                    player.getBonus(),
                    player.getChanceOfPlayingNextRound()
            );
            playerViews.add(view);
        }
        return playerViews;
    }

    public BigDecimal formatPlayerCost(int cost) {
        return BigDecimal.valueOf(cost).movePointLeft(1);
    }

    private void validatePaging(int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page must be >= 0 (got " + page + ")");
        }
        if (size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "size must be between 1 and 100 (got " + size + ")");
        }
    }
}
