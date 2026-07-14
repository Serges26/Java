package datasource.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

import java.util.UUID;

@Entity
@Table(name = "games")
public class DsGame {

    @Id
    private UUID uuid;

    @Embedded
    private DsBoard board;

    private String mode;

    private UUID firstPlayerUuid;
    private UUID secondPlayerUuid;

    private String firstPlayerMark;
    private String secondPlayerMark;

    private String stateType;
    private UUID stateUserUuid;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public DsGame() {
    }

    public DsGame(UUID uuid,
                  DsBoard board,
                  String mode,
                  UUID firstPlayerUuid,
                  UUID secondPlayerUuid,
                  String firstPlayerMark,
                  String secondPlayerMark,
                  String stateType,
                  UUID stateUserUuid) {
        this.uuid = uuid;
        this.board = board;
        this.mode = mode;
        this.firstPlayerUuid = firstPlayerUuid;
        this.secondPlayerUuid = secondPlayerUuid;
        this.firstPlayerMark = firstPlayerMark;
        this.secondPlayerMark = secondPlayerMark;
        this.stateType = stateType;
        this.stateUserUuid = stateUserUuid;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public DsBoard getBoard() {
        return board;
    }

    public void setBoard(DsBoard board) {
        this.board = board;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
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

    public String getFirstPlayerMark() {
        return firstPlayerMark;
    }

    public void setFirstPlayerMark(String firstPlayerMark) {
        this.firstPlayerMark = firstPlayerMark;
    }

    public String getSecondPlayerMark() {
        return secondPlayerMark;
    }

    public void setSecondPlayerMark(String secondPlayerMark) {
        this.secondPlayerMark = secondPlayerMark;
    }

    public String getStateType() {
        return stateType;
    }

    public void setStateType(String stateType) {
        this.stateType = stateType;
    }

    public UUID getStateUserUuid() {
        return stateUserUuid;
    }

    public void setStateUserUuid(UUID stateUserUuid) {
        this.stateUserUuid = stateUserUuid;
    }

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}