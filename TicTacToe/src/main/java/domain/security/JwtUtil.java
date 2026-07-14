package domain.security;

import domain.model.JwtAuthentication;
import domain.model.Role;
import io.jsonwebtoken.Claims;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class JwtUtil {

    public JwtAuthentication generateAuthentication(Claims claims) {
        UUID uuid = UUID.fromString(claims.get("uuid", String.class));

        List<String> roleNames = claims.get("roles", List.class);

        List<Role> roles = roleNames.stream()
                .map(Role::valueOf)
                .toList();

        return new JwtAuthentication(uuid, roles);
    }
}