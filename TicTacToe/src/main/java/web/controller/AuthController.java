package web.controller;

import domain.model.DomainUser;
import domain.model.JwtAuthentication;
import domain.service.AuthService;
import domain.service.UserService;
import org.springframework.web.bind.annotation.*;
import web.model.JwtRequest;
import web.model.JwtResponse;
import web.model.RefreshJwtRequest;
import web.model.UserInfoResponse;

import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/signup")
    public boolean signup(@RequestBody JwtRequest request) {
        return userService.createUser(request.getLogin(), request.getPassword());
    }

    @PostMapping("/login")
    public JwtResponse login(@RequestBody JwtRequest request) {
        return authService.login(request);
    }

    @PostMapping("/access")
    public JwtResponse getAccessToken(@RequestBody RefreshJwtRequest request) {
        return authService.getAccessToken(request);
    }

    @PostMapping("/refresh")
    public JwtResponse getRefreshToken(@RequestBody RefreshJwtRequest request) {
        return authService.getRefreshToken(request);
    }

    @GetMapping("/me")
    public UserInfoResponse getUserInfo() {
        JwtAuthentication authentication = authService.getAuthentication();

        UUID uuid = (UUID) authentication.getPrincipal();

        DomainUser user = userService.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        return new UserInfoResponse(
                user.getUuid(),
                user.getLogin(),
                user.getRoles()
        );
    }
}