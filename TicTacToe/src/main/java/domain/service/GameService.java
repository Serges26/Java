package domain.service;

import domain.model.DomainBoard;
import domain.model.DomainGame;
import domain.model.GameMode;
import domain.model.GameStatus;
import domain.model.LeaderInfo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameService {

    // Проверка окончания игры
    GameStatus checkGameEnd(DomainBoard board);

    // Проверка, что пользовательский ход корректный (и не переписаны старые ходы)
    void validateMove(DomainGame previous, DomainGame incoming);

    // Сделать ход компьютера
    DomainGame makeComputerMove(DomainGame game);
    DomainGame createGame(UUID creatorUuid, GameMode mode);
    DomainGame joinGame(UUID gameUuid, UUID userUuid);
    List<DomainGame> getAvailableGames();
    Optional<DomainGame> getGameByUuid(UUID uuid);
    DomainGame processUserMove(UUID uuid, DomainGame incoming);
    List<DomainGame> getFinishedGamesByUserUuid(UUID userUuid);
    List<LeaderInfo> getLeaders(int limit);
}
