package domain.model;

import java.util.UUID;

public class LeaderInfo {
    private UUID userUuid;
    private String login;
    private double winRatio;

    public LeaderInfo(UUID userUuid, String login, double winRatio) {
        this.userUuid = userUuid;
        this.login = login;
        this.winRatio = winRatio;
    }

    public UUID getUserUuid() {
        return userUuid;
    }

    public String getLogin() {
        return login;
    }

    public double getWinRatio() {
        return winRatio;
    }
}