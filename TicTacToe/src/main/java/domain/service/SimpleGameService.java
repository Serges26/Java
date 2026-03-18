package domain.service;

import domain.exception.InvalidGameException;
import domain.model.DomainBoard;
import domain.model.DomainGame;
import domain.model.GameStatus;

public class SimpleGameService implements GameService {

    // conventions
    private static final int EMPTY = 0;
    private static final int X = 1;   // human
    private static final int O = -1;  // computer

    @Override
    public GameStatus checkGameEnd(DomainBoard board) {
        return GameRules.checkGameEnd(board);
    }

    @Override
    public void validateMove(DomainGame previous, DomainGame incoming) {
        if (previous == null) {
            // новая игра: проверим базовые правила
            validateBoardValues(incoming.getBoard());
            validateSingleNewXMove(null, incoming.getBoard());
            return;
        }

        if (!previous.getUuid().equals(incoming.getUuid())) {
            throw new InvalidGameException("UUID mismatch");
        }

        validateBoardValues(incoming.getBoard());

        // нельзя менять уже проставленные клетки
        DomainBoard oldB = previous.getBoard();
        DomainBoard newB = incoming.getBoard();

        int diffX = 0;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int oldV = oldB.get(r, c);
                int newV = newB.get(r, c);

                if (oldV != EMPTY && newV != oldV) {
                    throw new InvalidGameException("Cannot change previous moves");
                }

                // считаем только новые X (ход пользователя)
                if (oldV == EMPTY && newV == X) diffX++;

                // запрещаем пользователю ставить O
                if (oldV == EMPTY && newV == O) {
                    throw new InvalidGameException("User cannot place O");
                }
            }
        }

        if (diffX != 1) {
            throw new InvalidGameException("User must make exactly one X move");
        }

        // если игра уже закончилась — ходить нельзя
        GameStatus prevStatus = checkGameEnd(previous.getBoard());
        if (prevStatus != GameStatus.IN_PROGRESS) {
            throw new InvalidGameException("Game already finished: " + prevStatus);
        }
    }

    @Override
    public DomainGame makeComputerMove(DomainGame game) {
        GameStatus status = checkGameEnd(game.getBoard());
        if (status != GameStatus.IN_PROGRESS) {
            return game; // уже закончилась
        }

        DomainBoard b = game.getBoard();
        // простой ход: первая свободная клетка
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (b.get(r, c) == EMPTY) {
                    DomainBoard updated = b.withMove(r, c, O);
                    return new DomainGame(game.getUuid(), updated);
                }
            }
        }
        return game;
    }

    private void validateBoardValues(DomainBoard board) {
        int[][] b = board.getCells();
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int v = b[r][c];
                if (v != EMPTY && v != X && v != O) {
                    throw new InvalidGameException("Invalid cell value at [" + r + "," + c + "]: " + v);
                }
            }
        }
    }

    private void validateSingleNewXMove(DomainBoard previous, DomainBoard incoming) {
        // для первой версии: просто требуем, чтобы на поле был ровно один X и ноль O
        int x = incoming.count(X);
        int o = incoming.count(O);
        if (x != 1 || o != 0) {
            throw new InvalidGameException("New game must start with exactly one X and no O");
        }
    }
}