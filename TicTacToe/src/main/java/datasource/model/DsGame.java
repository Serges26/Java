package datasource.model;

import java.util.UUID;

public final class DsGame {
    private final UUID uuid;
    private final DsBoard board;

    public DsGame(UUID uuid, DsBoard board) {
        this.uuid = uuid;
        this.board = board;
    }

    public UUID getUuid() {
        return uuid;
    }

    public DsBoard getBoard() {
        return board;
    }
}