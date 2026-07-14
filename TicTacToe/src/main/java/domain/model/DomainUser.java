package domain.model;

import java.util.List;
import java.util.UUID;

public class DomainUser {
    private UUID uuid;
    private String login;
    private String password;
    private List<Role> roles;

    public DomainUser() {
    }

    public DomainUser(UUID uuid, String login, String password, List<Role> roles) {
        this.uuid = uuid;
        this.login = login;
        this.password = password;
        this.roles = roles;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
    public List<Role> getRoles() {
        return roles;
    }
    public void setRoles(List<Role> roles) {
        this.roles = roles;
    }
}