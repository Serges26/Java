package domain.service;

import domain.model.DomainBoard;
import domain.model.DomainGame;
import domain.model.GameStatus;

public interface GameService {

    // Проверка окончания игры
    GameStatus checkGameEnd(DomainBoard board);

    // Проверка, что пользовательский ход корректный (и не переписаны старые ходы)
    void validateMove(DomainGame previous, DomainGame incoming);

    // Сделать ход компьютера
    DomainGame makeComputerMove(DomainGame game);
}
