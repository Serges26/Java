package domain.model;

import java.util.UUID;

public class GameState {
    private GameStateType type;
    private UUID userUuid;

    public GameState() {
    }

    public GameState(GameStateType type, UUID userUuid) {
        this.type = type;
        this.userUuid = userUuid;
    }

    public GameStateType getType() {
        return type;
    }

    public void setType(GameStateType type) {
        this.type = type;
    }

    public UUID getUserUuid() {
        return userUuid;
    }

    public void setUserUuid(UUID userUuid) {
        this.userUuid = userUuid;
    }
}