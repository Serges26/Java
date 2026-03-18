package domain.model;

import java.util.UUID;

public final class DomainGame {
    private final UUID uuid;
    private final DomainBoard board;

    public DomainGame(UUID uuid, DomainBoard board) {
        if (uuid == null) throw new IllegalArgumentException("uuid is null");
        if (board == null) throw new IllegalArgumentException("board is null");
        this.uuid = uuid;
        this.board = board;
    }

    public UUID getUuid() {
        return uuid;
    }

    public DomainBoard getBoard() {
        return board;
    }
}
