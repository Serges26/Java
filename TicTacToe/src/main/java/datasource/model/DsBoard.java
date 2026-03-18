package datasource.model;

public final class DsBoard {
    private final int[][] cells;

    public DsBoard(int[][] cells) {
        this.cells = cells;
    }

    public int[][] getCells() {
        return cells;
    }
}