package datasource.service;

import datasource.mapper.DomainDsMapper;
import datasource.repository.GameRepository;
import domain.exception.InvalidGameException;
import domain.model.DomainBoard;
import domain.model.DomainGame;
import domain.model.GameStatus;
import domain.service.GameRules;
import domain.service.GameService;

import java.util.UUID;

public class GameServiceImpl implements GameService {

    private static final int EMPTY = 0;
    private static final int X = 1;
    private static final int O = -1;

    private final GameRepository repository;

    public GameServiceImpl(GameRepository repository) {
        this.repository = repository;
    }

    public DomainGame processUserMove(UUID uuid, DomainGame incoming) {
        DomainGame previous = repository.findById(uuid)
                .map(DomainDsMapper::toDomain)
                .orElse(null);

        // validate
        validateMove(previous, incoming);

        // если игра закончилась после хода пользователя — сохраняем и отдаём
        GameStatus afterUser = checkGameEnd(incoming.getBoard());
        if (afterUser != GameStatus.IN_PROGRESS) {
            repository.save(DomainDsMapper.toDs(incoming));
            return incoming;
        }

        // ход компьютера (пока простой)
        DomainGame afterComputer = makeComputerMove(incoming);

        // сохраняем
        repository.save(DomainDsMapper.toDs(afterComputer));
        return afterComputer;
    }

    @Override
    public GameStatus checkGameEnd(DomainBoard board) {
        return GameRules.checkGameEnd(board);
    }

    @Override
    public void validateMove(DomainGame previous, DomainGame incoming) {
        if (incoming == null) throw new InvalidGameException("Game is null");
        if (incoming.getUuid() == null) throw new InvalidGameException("UUID is null");
        if (incoming.getBoard() == null) throw new InvalidGameException("Board is null");

        validateBoardValues(incoming.getBoard());

        DomainBoard newB = incoming.getBoard();

        int newXCount = newB.count(X);
        int newOCount = newB.count(O);

        // базовое правило: X всегда ходит первым, и разница ходов не может быть больше 1
        if (!(newXCount == newOCount || newXCount == newOCount + 1)) {
            throw new InvalidGameException("Invalid move counts: X=" + newXCount + " O=" + newOCount);
        }

        if (previous == null) {
            // Новая игра: ожидаем ровно один X и ноль O
            if (newXCount != 1 || newOCount != 0) {
                throw new InvalidGameException("New game must start with exactly one X and no O");
            }
            return;
        }

        if (!previous.getUuid().equals(incoming.getUuid())) {
            throw new InvalidGameException("UUID mismatch");
        }

        // если игра уже закончилась — запрещаем любые изменения
        GameStatus prevStatus = checkGameEnd(previous.getBoard());
        if (prevStatus != GameStatus.IN_PROGRESS) {
            throw new InvalidGameException("Game already finished: " + prevStatus);
        }

        DomainBoard oldB = previous.getBoard();
        int oldXCount = oldB.count(X);
        int oldOCount = oldB.count(O);

        // В сохранённой позиции перед ходом пользователя должно быть X == O (компьютер уже сходил)
        // (у нас цикл: пользователь прислал позицию ПОСЛЕ своего хода, а в репо лежит ПОСЛЕ хода компьютера)
        if (oldXCount != oldOCount) {
            throw new InvalidGameException("Corrupted stored game state: X=" + oldXCount + " O=" + oldOCount);
        }

        // После хода пользователя должно стать X == O + 1
        if (newXCount != newOCount + 1) {
            throw new InvalidGameException("After user move must be X == O + 1 (X=" + newXCount + " O=" + newOCount + ")");
        }

        int newXMoves = 0;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int oldV = oldB.get(r, c);
                int newV = newB.get(r, c);

                // нельзя менять старые ходы
                if (oldV != EMPTY && newV != oldV) {
                    throw new InvalidGameException("Cannot change previous moves");
                }

                // пользователь не может ставить O в пустую клетку
                if (oldV == EMPTY && newV == O) {
                    throw new InvalidGameException("User cannot place O");
                }

                // новые X — считаем
                if (oldV == EMPTY && newV == X) {
                    newXMoves++;
                }

                // нельзя "стереть" клетку: oldV != 0 уже обработано выше, но для пустых тоже запретим 1->0 через diff check ниже
            }
        }

        // пользователь должен добавить ровно один X
        if (newXMoves != 1) {
            throw new InvalidGameException("User must make exactly one X move");
        }

    }

    @Override
    public DomainGame makeComputerMove(DomainGame game) {
        if (checkGameEnd(game.getBoard()) != GameStatus.IN_PROGRESS) {
            return game;
        }

        int[][] board = game.getBoard().getCells();

        int bestScore = Integer.MIN_VALUE;
        int bestR = -1;
        int bestC = -1;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (board[r][c] == EMPTY) {
                    board[r][c] = O; // пробуем ход компьютера
                    int score = minimax(board, 0, false);
                    board[r][c] = EMPTY;

                    if (score > bestScore) {
                        bestScore = score;
                        bestR = r;
                        bestC = c;
                    }
                }
            }
        }

        if (bestR == -1) return game; // нет ходов

        return new DomainGame(game.getUuid(), game.getBoard().withMove(bestR, bestC, O));
    }
    private int minimax(int[][] board, int depth, boolean isMaximizing) {
        GameStatus status = evaluateBoard(board);
        if (status == GameStatus.O_WON) return 10 - depth;   // O (комп) победил
        if (status == GameStatus.X_WON) return depth - 10;   // X (чел) победил
        if (status == GameStatus.DRAW)  return 0;

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == EMPTY) {
                        board[r][c] = O;
                        best = Math.max(best, minimax(board, depth + 1, false));
                        board[r][c] = EMPTY;
                    }
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    if (board[r][c] == EMPTY) {
                        board[r][c] = X;
                        best = Math.min(best, minimax(board, depth + 1, true));
                        board[r][c] = EMPTY;
                    }
                }
            }
            return best;
        }
    }

    private GameStatus evaluateBoard(int[][] b) {
        // rows
        for (int r = 0; r < 3; r++) {
            int sum = b[r][0] + b[r][1] + b[r][2];
            if (sum == 3) return GameStatus.X_WON;
            if (sum == -3) return GameStatus.O_WON;
        }
        // cols
        for (int c = 0; c < 3; c++) {
            int sum = b[0][c] + b[1][c] + b[2][c];
            if (sum == 3) return GameStatus.X_WON;
            if (sum == -3) return GameStatus.O_WON;
        }
        // diags
        int d1 = b[0][0] + b[1][1] + b[2][2];
        if (d1 == 3) return GameStatus.X_WON;
        if (d1 == -3) return GameStatus.O_WON;

        int d2 = b[0][2] + b[1][1] + b[2][0];
        if (d2 == 3) return GameStatus.X_WON;
        if (d2 == -3) return GameStatus.O_WON;

        // draw / in progress
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                if (b[r][c] == EMPTY) return GameStatus.IN_PROGRESS;
            }
        }
        return GameStatus.DRAW;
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
}