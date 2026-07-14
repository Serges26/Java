package web.model;

import domain.model.Role;

import java.util.List;
import java.util.UUID;

public class UserInfoResponse {
    private UUID uuid;
    private String login;
    private List<Role> roles;

    public UserInfoResponse(UUID uuid, String login, List<Role> roles) {
        this.uuid = uuid;
        this.login = login;
        this.roles = roles;
    }

    public UUID getUuid() {
        return uuid;
    }

    public String getLogin() {
        return login;
    }

    public List<Role> getRoles() {
        return roles;
    }
}