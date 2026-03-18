package web.model;

public class WebBoard {
    private int[][] cells;

    public WebBoard() {}

    public WebBoard(int[][] cells) {
        this.cells = cells;
    }

    public int[][] getCells() {
        return cells;
    }

    public void setCells(int[][] cells) {
        this.cells = cells;
    }
}