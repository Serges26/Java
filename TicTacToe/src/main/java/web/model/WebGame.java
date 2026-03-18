package web.model;

import java.util.UUID;

public class WebGame {
    private UUID uuid;
    private WebBoard board;

    public WebGame() {}

    public WebGame(UUID uuid, WebBoard board) {
        this.uuid = uuid;
        this.board = board;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public WebBoard getBoard() {
        return board;
    }

    public void setBoard(WebBoard board) {
        this.board = board;
    }
}