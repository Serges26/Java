package domain.service;



import domain.model.DomainBoard;
import domain.model.GameStatus;

public final class GameRules {

    private GameRules() {}

    public static GameStatus checkGameEnd(DomainBoard board) {
        int[][] b = board.getCells();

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

        // diagonals
        int d1 = b[0][0] + b[1][1] + b[2][2];
        if (d1 == 3) return GameStatus.X_WON;
        if (d1 == -3) return GameStatus.O_WON;

        int d2 = b[0][2] + b[1][1] + b[2][0];
        if (d2 == 3) return GameStatus.X_WON;
        if (d2 == -3) return GameStatus.O_WON;

        // draw / in progress
        if (!board.hasEmpty()) return GameStatus.DRAW;
        return GameStatus.IN_PROGRESS;
    }
}