package domain.security;

import domain.model.DomainUser;
import domain.model.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Component
public class JwtProvider {

    private final SecretKey accessSecret = Keys.hmacShaKeyFor(
            "access-secret-key-access-secret-key-123456".getBytes(StandardCharsets.UTF_8)
    );

    private final SecretKey refreshSecret = Keys.hmacShaKeyFor(
            "refresh-secret-key-refresh-secret-key-123456".getBytes(StandardCharsets.UTF_8)
    );

    private final long accessTokenValidity = 15 * 60 * 1000;
    private final long refreshTokenValidity = 30L * 24 * 60 * 60 * 1000;

    public String generateAccessToken(DomainUser user) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + accessTokenValidity);

        return Jwts.builder()
                .subject(user.getLogin())
                .claim("uuid", user.getUuid().toString())
                .claim("roles", user.getRoles().stream().map(Role::name).toList())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(accessSecret)
                .compact();
    }

    public String generateRefreshToken(DomainUser user) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + refreshTokenValidity);

        return Jwts.builder()
                .subject(user.getLogin())
                .claim("uuid", user.getUuid().toString())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(refreshSecret)
                .compact();
    }

    public boolean validateAccessToken(String accessToken) {
        return validateToken(accessToken, accessSecret);
    }

    public boolean validateRefreshToken(String refreshToken) {
        return validateToken(refreshToken, refreshSecret);
    }

    public Claims getAccessClaims(String token) {
        return getClaims(token, accessSecret);
    }

    public Claims getRefreshClaims(String token) {
        return getClaims(token, refreshSecret);
    }

    private boolean validateToken(String token, SecretKey secret) {
        try {
            Jwts.parser()
                    .verifyWith(secret)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception exception) {
            return false;
        }
    }

    private Claims getClaims(String token, SecretKey secret) {
        return Jwts.parser()
                .verifyWith(secret)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}