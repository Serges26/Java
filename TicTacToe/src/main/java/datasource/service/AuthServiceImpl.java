package datasource.service;

import domain.service.AuthService;
import domain.service.UserService;
import org.springframework.stereotype.Service;
import java.util.UUID;
import domain.model.DomainUser;
import domain.model.JwtAuthentication;
import domain.security.JwtProvider;
import io.jsonwebtoken.Claims;
import org.springframework.security.core.context.SecurityContextHolder;
import web.model.JwtRequest;
import web.model.JwtResponse;
import web.model.RefreshJwtRequest;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final JwtProvider jwtProvider;

    public AuthServiceImpl(UserService userService, JwtProvider jwtProvider) {
        this.userService = userService;
        this.jwtProvider = jwtProvider;
    }

    @Override
    public JwtResponse login(JwtRequest request) {
        DomainUser user = userService
                .findByLoginAndPassword(request.getLogin(), request.getPassword())
                .orElseThrow(() -> new RuntimeException("Неверный логин или пароль"));

        String accessToken = jwtProvider.generateAccessToken(user);
        String refreshToken = jwtProvider.generateRefreshToken(user);

        return new JwtResponse("Bearer", accessToken, refreshToken);
    }

    @Override
    public JwtResponse getAccessToken(RefreshJwtRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtProvider.validateRefreshToken(refreshToken)) {
            throw new RuntimeException("Невалидный refresh token");
        }

        Claims claims = jwtProvider.getRefreshClaims(refreshToken);
        UUID uuid = UUID.fromString(claims.get("uuid", String.class));

        DomainUser user = userService
                .findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        String newAccessToken = jwtProvider.generateAccessToken(user);

        return new JwtResponse("Bearer", newAccessToken, refreshToken);
    }

    @Override
    public JwtResponse getRefreshToken(RefreshJwtRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!jwtProvider.validateRefreshToken(refreshToken)) {
            throw new RuntimeException("Невалидный refresh token");
        }

        Claims claims = jwtProvider.getRefreshClaims(refreshToken);
        UUID uuid = UUID.fromString(claims.get("uuid", String.class));

        DomainUser user = userService
                .findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        String newAccessToken = jwtProvider.generateAccessToken(user);
        String newRefreshToken = jwtProvider.generateRefreshToken(user);

        return new JwtResponse("Bearer", newAccessToken, newRefreshToken);
    }

    @Override
    public JwtAuthentication getAuthentication() {
        return (JwtAuthentication) SecurityContextHolder
                .getContext()
                .getAuthentication();
    }
}