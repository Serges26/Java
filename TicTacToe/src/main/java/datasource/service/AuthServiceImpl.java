package datasource.service;

import domain.service.AuthService;
import domain.service.UserService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;

    public AuthServiceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public boolean signUp(String login, String password) {
        return userService.createUser(login, password);
    }

    @Override
    public Optional<UUID> login(String base64Credentials) {
        try {
            String decoded = new String(
                    Base64.getDecoder().decode(base64Credentials),
                    StandardCharsets.UTF_8
            );

            String[] parts = decoded.split(":");

            if (parts.length != 2) {
                return Optional.empty();
            }

            String login = parts[0];
            String password = parts[1];

            return userService.findByLoginAndPassword(login, password)
                    .map(user -> user.getUuid());

        } catch (Exception e) {
            return Optional.empty();
        }
    }
}