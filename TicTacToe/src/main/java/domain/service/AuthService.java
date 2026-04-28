package domain.service;

import java.util.Optional;
import java.util.UUID;

public interface AuthService {
    boolean signUp(String login, String password);
    Optional<UUID> login(String base64Credentials);
}