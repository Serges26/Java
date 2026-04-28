package datasource.model;

import datasource.converter.BoardCellsConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;

@Embeddable
public class DsBoard {

    @Convert(converter = BoardCellsConverter.class)
    @Column(name = "cells", nullable = false, columnDefinition = "TEXT")
    private int[][] cells;

    public DsBoard() {
    }

    public DsBoard(int[][] cells) {
        this.cells = cells;
    }

    public int[][] getCells() {
        return cells;
    }

    public void setCells(int[][] cells) {
        this.cells = cells;
    }
}