package domain.model;

import java.util.Arrays;

public final class DomainBoard {
    public static final int SIZE = 3;

    // 0 = empty, 1 = X (human), -1 = O (computer)
    private final int[][] cells;

    public DomainBoard(int[][] cells) {
        validateShape(cells);
        this.cells = deepCopy(cells);
    }

    public int[][] getCells() {
        return deepCopy(cells);
    }

    public int get(int r, int c) {
        return cells[r][c];
    }

    public DomainBoard withMove(int r, int c, int value) {
        int[][] copy = deepCopy(cells);
        copy[r][c] = value;
        return new DomainBoard(copy);
    }

    public boolean hasEmpty() {
        for (int[] row : cells) {
            for (int v : row) {
                if (v == 0) return true;
            }
        }
        return false;
    }

    public int count(int value) {
        int cnt = 0;
        for (int[] row : cells) {
            for (int v : row) {
                if (v == value) cnt++;
            }
        }
        return cnt;
    }

    private static void validateShape(int[][] cells) {
        if (cells == null || cells.length != SIZE) {
            throw new IllegalArgumentException("Board must be 3x3");
        }
        for (int i = 0; i < SIZE; i++) {
            if (cells[i] == null || cells[i].length != SIZE) {
                throw new IllegalArgumentException("Board must be 3x3");
            }
        }
    }

    private static int[][] deepCopy(int[][] src) {
        int[][] dst = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            dst[i] = Arrays.copyOf(src[i], SIZE);
        }
        return dst;
    }
}