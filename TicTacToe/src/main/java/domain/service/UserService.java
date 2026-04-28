package domain.service;

import domain.model.DomainUser;

import java.util.Optional;
import java.util.UUID;

public interface UserService {
    boolean createUser(String login, String password);
    Optional<DomainUser> findByLogin(String login);
    Optional<DomainUser> findByLoginAndPassword(String login, String password);
    Optional<DomainUser> findByUuid(UUID uuid);
}