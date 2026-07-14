package domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class DomainGame {
    private UUID uuid;
    private DomainBoard board;

    private GameMode mode;

    private UUID firstPlayerUuid;
    private UUID secondPlayerUuid;

    private PlayerMark firstPlayerMark;
    private PlayerMark secondPlayerMark;

    private GameState state;

    private LocalDateTime createdAt;

    public DomainGame() {
    }

    public DomainGame(UUID uuid,
                      DomainBoard board,
                      GameMode mode,
                      UUID firstPlayerUuid,
                      UUID secondPlayerUuid,
                      PlayerMark firstPlayerMark,
                      PlayerMark secondPlayerMark,
                      GameState state) {
        if (uuid == null) throw new IllegalArgumentException("uuid is null");
        if (board == null) throw new IllegalArgumentException("board is null");
        this.uuid = uuid;
        this.board = board;
        this.mode = mode;
        this.firstPlayerUuid = firstPlayerUuid;
        this.secondPlayerUuid = secondPlayerUuid;
        this.firstPlayerMark = firstPlayerMark;
        this.secondPlayerMark = secondPlayerMark;
        this.state = state;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public DomainBoard getBoard() {
        return board;
    }

    public void setBoard(DomainBoard board) {
        this.board = board;
    }

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = mode;
    }

    public UUID getFirstPlayerUuid() {
        return firstPlayerUuid;
    }

    public void setFirstPlayerUuid(UUID firstPlayerUuid) {
        this.firstPlayerUuid = firstPlayerUuid;
    }

    public UUID getSecondPlayerUuid() {
        return secondPlayerUuid;
    }

    public void setSecondPlayerUuid(UUID secondPlayerUuid) {
        this.secondPlayerUuid = secondPlayerUuid;
    }

    public PlayerMark getFirstPlayerMark() {
        return firstPlayerMark;
    }

    public void setFirstPlayerMark(PlayerMark firstPlayerMark) {
        this.firstPlayerMark = firstPlayerMark;
    }

    public PlayerMark getSecondPlayerMark() {
        return secondPlayerMark;
    }

    public void setSecondPlayerMark(PlayerMark secondPlayerMark) {
        this.secondPlayerMark = secondPlayerMark;
    }

    public GameState getState() {
        return state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public LocalDateTime getCreatedAt() {return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt;}
}