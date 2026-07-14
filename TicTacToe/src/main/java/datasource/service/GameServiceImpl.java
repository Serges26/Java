package datasource.service;

import datasource.mapper.DomainDsMapper;
import datasource.model.DsGame;
import datasource.repository.GameRepository;
import domain.exception.InvalidGameException;
import domain.model.DomainBoard;
import domain.model.DomainGame;
import domain.model.GameMode;
import domain.model.GameState;
import domain.model.GameStateType;
import domain.model.GameStatus;
import domain.model.PlayerMark;
import domain.service.GameRules;
import domain.service.GameService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import domain.model.LeaderInfo;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GameServiceImpl implements GameService {

    private static final int EMPTY = 0;
    private static final int X = 1;
    private static final int O = -1;

    private final GameRepository repository;

    public GameServiceImpl(GameRepository repository) {
        this.repository = repository;
    }

    @Override
    public DomainGame createGame(UUID creatorUuid, GameMode mode) {
        int[][] cells = {
                {0, 0, 0},
                {0, 0, 0},
                {0, 0, 0}
        };

        DomainGame game;

        if (mode == GameMode.VS_COMPUTER) {
            game = new DomainGame(
                    UUID.randomUUID(),
                    new DomainBoard(cells),
                    GameMode.VS_COMPUTER,
                    creatorUuid,
                    null,
                    PlayerMark.CROSS,
                    PlayerMark.ZERO,
                    new GameState(GameStateType.PLAYER_TURN, creatorUuid)
            );
        } else {
            game = new DomainGame(
                    UUID.randomUUID(),
                    new DomainBoard(cells),
                    GameMode.VS_USER,
                    creatorUuid,
                    null,
                    PlayerMark.CROSS,
                    PlayerMark.ZERO,
                    new GameState(GameStateType.WAITING_FOR_PLAYERS, null)
            );
        }

        DsGame saved = repository.save(DomainDsMapper.toDs(game));
        return DomainDsMapper.toDomain(saved);
    }

    @Override
    public DomainGame processUserMove(UUID uuid, DomainGame incoming) {
        DomainGame previous = repository.findById(uuid)
                .map(DomainDsMapper::toDomain)
                .orElseThrow(() -> new InvalidGameException("Game not found"));

        UUID currentUserUuid = getCurrentUserUuid();

        if (previous.getMode() == GameMode.VS_USER) {
            return processUserVsUserMove(previous, incoming, currentUserUuid);
        }

        return processUserVsComputerMove(previous, incoming, currentUserUuid);
    }

    private DomainGame processUserVsComputerMove(DomainGame previous,
                                                 DomainGame incoming,
                                                 UUID currentUserUuid) {
        if (!previous.getFirstPlayerUuid().equals(currentUserUuid)) {
            throw new InvalidGameException("Only game owner can play against computer");
        }

        if (previous.getState() == null
                || previous.getState().getType() != GameStateType.PLAYER_TURN
                || !currentUserUuid.equals(previous.getState().getUserUuid())) {
            throw new InvalidGameException("Not your turn");
        }

        validateMove(previous, incoming);

        GameStatus afterUser = checkGameEnd(incoming.getBoard());
        if (afterUser != GameStatus.IN_PROGRESS) {
            DomainGame finished = buildFinishedVsComputerGame(previous, incoming.getBoard(), afterUser);
            repository.save(DomainDsMapper.toDs(finished));
            return finished;
        }

        DomainGame afterComputer = makeComputerMove(
                buildGame(
                        previous,
                        incoming.getBoard(),
                        new GameState(GameStateType.PLAYER_TURN, currentUserUuid)
                )
        );

        GameStatus afterComputerStatus = checkGameEnd(afterComputer.getBoard());
        if (afterComputerStatus != GameStatus.IN_PROGRESS) {
            DomainGame finished = buildFinishedVsComputerGame(previous, afterComputer.getBoard(), afterComputerStatus);
            repository.save(DomainDsMapper.toDs(finished));
            return finished;
        }

        DomainGame inProgress = buildGame(
                previous,
                afterComputer.getBoard(),
                new GameState(GameStateType.PLAYER_TURN, previous.getFirstPlayerUuid())
        );

        repository.save(DomainDsMapper.toDs(inProgress));
        return inProgress;
    }

    private DomainGame processUserVsUserMove(DomainGame previous,
                                             DomainGame incoming,
                                             UUID currentUserUuid) {
        if (previous.getSecondPlayerUuid() == null) {
            throw new InvalidGameException("Waiting for second player");
        }

        if (previous.getState() == null || previous.getState().getType() != GameStateType.PLAYER_TURN) {
            throw new InvalidGameException("Game is not in active player turn state");
        }

        if (!currentUserUuid.equals(previous.getState().getUserUuid())) {
            throw new InvalidGameException("Not your turn");
        }

        validateMoveVsUser(previous, incoming, currentUserUuid);

        GameStatus status = checkGameEnd(incoming.getBoard());
        if (status != GameStatus.IN_PROGRESS) {
            DomainGame finished = buildFinishedVsUserGame(previous, incoming.getBoard(), status);
            repository.save(DomainDsMapper.toDs(finished));
            return finished;
        }

        UUID nextPlayer = currentUserUuid.equals(previous.getFirstPlayerUuid())
                ? previous.getSecondPlayerUuid()
                : previous.getFirstPlayerUuid();

        DomainGame updated = buildGame(
                previous,
                incoming.getBoard(),
                new GameState(GameStateType.PLAYER_TURN, nextPlayer)
        );

        repository.save(DomainDsMapper.toDs(updated));
        return updated;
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

        if (!(newXCount == newOCount || newXCount == newOCount + 1)) {
            throw new InvalidGameException("Invalid move counts: X=" + newXCount + " O=" + newOCount);
        }

        if (previous == null) {
            if (newXCount != 1 || newOCount != 0) {
                throw new InvalidGameException("New game must start with exactly one X and no O");
            }
            return;
        }

        if (!previous.getUuid().equals(incoming.getUuid())) {
            throw new InvalidGameException("UUID mismatch");
        }

        GameStatus prevStatus = checkGameEnd(previous.getBoard());
        if (prevStatus != GameStatus.IN_PROGRESS) {
            throw new InvalidGameException("Game already finished: " + prevStatus);
        }

        DomainBoard oldB = previous.getBoard();
        int oldXCount = oldB.count(X);
        int oldOCount = oldB.count(O);

        if (oldXCount != oldOCount) {
            throw new InvalidGameException("Corrupted stored game state: X=" + oldXCount + " O=" + oldOCount);
        }

        if (newXCount != newOCount + 1) {
            throw new InvalidGameException(
                    "After user move must be X == O + 1 (X=" + newXCount + " O=" + newOCount + ")"
            );
        }

        int newXMoves = 0;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int oldV = oldB.get(r, c);
                int newV = newB.get(r, c);

                if (oldV != EMPTY && newV != oldV) {
                    throw new InvalidGameException("Cannot change previous moves");
                }

                if (oldV == EMPTY && newV == O) {
                    throw new InvalidGameException("User cannot place O");
                }

                if (oldV == EMPTY && newV == X) {
                    newXMoves++;
                }
            }
        }

        if (newXMoves != 1) {
            throw new InvalidGameException("User must make exactly one X move");
        }
    }

    private void validateMoveVsUser(DomainGame previous,
                                    DomainGame incoming,
                                    UUID currentUserUuid) {
        if (incoming == null) throw new InvalidGameException("Game is null");
        if (incoming.getUuid() == null) throw new InvalidGameException("UUID is null");
        if (incoming.getBoard() == null) throw new InvalidGameException("Board is null");

        if (!previous.getUuid().equals(incoming.getUuid())) {
            throw new InvalidGameException("UUID mismatch");
        }

        validateBoardValues(incoming.getBoard());

        DomainBoard oldB = previous.getBoard();
        DomainBoard newB = incoming.getBoard();

        int expectedValue;
        if (currentUserUuid.equals(previous.getFirstPlayerUuid())) {
            expectedValue = X;
        } else if (currentUserUuid.equals(previous.getSecondPlayerUuid())) {
            expectedValue = O;
        } else {
            throw new InvalidGameException("User is not a participant of this game");
        }

        int changedCells = 0;

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                int oldV = oldB.get(r, c);
                int newV = newB.get(r, c);

                if (oldV != newV) {
                    if (oldV != EMPTY) {
                        throw new InvalidGameException("Cannot change already occupied cell");
                    }
                    if (newV != expectedValue) {
                        throw new InvalidGameException("You can place only your own mark");
                    }
                    changedCells++;
                }
            }
        }

        if (changedCells != 1) {
            throw new InvalidGameException("Exactly one move must be made");
        }

        int newXCount = newB.count(X);
        int newOCount = newB.count(O);

        if (!(newXCount == newOCount || newXCount == newOCount + 1)) {
            throw new InvalidGameException("Invalid move counts after move");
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
                    board[r][c] = O;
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

        if (bestR == -1) {
            return game;
        }

        return buildGame(
                game,
                game.getBoard().withMove(bestR, bestC, O),
                game.getState()
        );
    }

    private int minimax(int[][] board, int depth, boolean isMaximizing) {
        GameStatus status = evaluateBoard(board);
        if (status == GameStatus.O_WON) return 10 - depth;
        if (status == GameStatus.X_WON) return depth - 10;
        if (status == GameStatus.DRAW) return 0;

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
        for (int r = 0; r < 3; r++) {
            int sum = b[r][0] + b[r][1] + b[r][2];
            if (sum == 3) return GameStatus.X_WON;
            if (sum == -3) return GameStatus.O_WON;
        }

        for (int c = 0; c < 3; c++) {
            int sum = b[0][c] + b[1][c] + b[2][c];
            if (sum == 3) return GameStatus.X_WON;
            if (sum == -3) return GameStatus.O_WON;
        }

        int d1 = b[0][0] + b[1][1] + b[2][2];
        if (d1 == 3) return GameStatus.X_WON;
        if (d1 == -3) return GameStatus.O_WON;

        int d2 = b[0][2] + b[1][1] + b[2][0];
        if (d2 == 3) return GameStatus.X_WON;
        if (d2 == -3) return GameStatus.O_WON;
        //НИЧЬЯ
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

    @Override
    public DomainGame joinGame(UUID gameUuid, UUID userUuid) {
        DomainGame game = repository.findById(gameUuid)
                .map(DomainDsMapper::toDomain)
                .orElseThrow(() -> new InvalidGameException("Game not found"));

        if (game.getMode() != GameMode.VS_USER) {
            throw new InvalidGameException("Only VS_USER games can be joined");
        }

        if (game.getSecondPlayerUuid() != null) {
            throw new InvalidGameException("Game already has two players");
        }

        if (game.getFirstPlayerUuid().equals(userUuid)) {
            throw new InvalidGameException("Cannot join your own game");
        }

        DomainGame updated = new DomainGame(
                game.getUuid(),
                game.getBoard(),
                game.getMode(),
                game.getFirstPlayerUuid(),
                userUuid,
                game.getFirstPlayerMark(),
                game.getSecondPlayerMark(),
                new GameState(
                        GameStateType.PLAYER_TURN,
                        game.getFirstPlayerUuid()
                )
        );

        updated.setCreatedAt(game.getCreatedAt());

        DsGame saved = repository.save(DomainDsMapper.toDs(updated));
        return DomainDsMapper.toDomain(saved);
    }

    @Override
    public List<DomainGame> getAvailableGames() {
        return repository.findByModeAndStateType("VS_USER", "WAITING_FOR_PLAYERS")
                .stream()
                .map(DomainDsMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<DomainGame> getGameByUuid(UUID uuid) {
        return repository.findById(uuid).map(DomainDsMapper::toDomain);
    }

    @Override
    public List<DomainGame> getFinishedGamesByUserUuid(UUID userUuid) {
        return repository.findFinishedGamesByUserUuid(userUuid)
                .stream()
                .map(DomainDsMapper::toDomain)
                .toList();
    }

    @Override
    public List<LeaderInfo> getLeaders(int limit) {
        return repository.findLeaders(PageRequest.of(0, limit));
    }

    private UUID getCurrentUserUuid() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new InvalidGameException("Unauthorized");
        }
        return UUID.fromString(auth.getName());
    }

    private DomainGame buildGame(DomainGame source, DomainBoard board, GameState state) {
        DomainGame game = new DomainGame(
                source.getUuid(),
                board,
                source.getMode(),
                source.getFirstPlayerUuid(),
                source.getSecondPlayerUuid(),
                source.getFirstPlayerMark(),
                source.getSecondPlayerMark(),
                state
        );

        game.setCreatedAt(source.getCreatedAt());

        return game;
    }

    private DomainGame buildFinishedVsComputerGame(DomainGame source,
                                                   DomainBoard board,
                                                   GameStatus status) {
        GameState state;

        if (status == GameStatus.X_WON) {
            state = new GameState(GameStateType.PLAYER_WIN, source.getFirstPlayerUuid());
        } else if (status == GameStatus.O_WON) {
            state = new GameState(GameStateType.PLAYER_WIN, null);
        } else {
            state = new GameState(GameStateType.DRAW, null);
        }

        return buildGame(source, board, state);
    }

    private DomainGame buildFinishedVsUserGame(DomainGame source,
                                               DomainBoard board,
                                               GameStatus status) {
        GameState state;

        if (status == GameStatus.X_WON) {
            state = new GameState(GameStateType.PLAYER_WIN, source.getFirstPlayerUuid());
        } else if (status == GameStatus.O_WON) {
            state = new GameState(GameStateType.PLAYER_WIN, source.getSecondPlayerUuid());
        } else {
            state = new GameState(GameStateType.DRAW, null);
        }

        return buildGame(source, board, state);
    }
}