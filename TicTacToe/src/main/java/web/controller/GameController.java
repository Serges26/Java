package web.controller;

import datasource.service.GameServiceImpl;
import domain.model.DomainGame;
import org.springframework.web.bind.annotation.*;
import web.mapper.WebDomainMapper;
import web.model.WebGame;
import domain.model.GameMode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;



@RestController
@RequestMapping("/game")
public class GameController {

    private final GameServiceImpl service;

    public GameController(GameServiceImpl service) {
        this.service = service;
    }

    @PostMapping("/{uuid}")
    public WebGame move(@PathVariable UUID uuid, @RequestBody WebGame webGame) {
        DomainGame incoming = WebDomainMapper.toDomain(webGame);
        DomainGame result = service.processUserMove(uuid, incoming);
        return WebDomainMapper.toWeb(result);
    }
    @PostMapping
    public WebGame createGame(@RequestParam("mode") String mode) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UUID currentUserUuid = UUID.fromString(authentication.getName());

        DomainGame game = service.createGame(currentUserUuid, GameMode.valueOf(mode));
        return WebDomainMapper.toWeb(game);
    }
    @PostMapping("/{uuid}/join")
    public WebGame joinGame(@PathVariable UUID uuid) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UUID userUuid = UUID.fromString(auth.getName());

        DomainGame game = service.joinGame(uuid, userUuid);
        return WebDomainMapper.toWeb(game);
    }
    @GetMapping("/available")
    public List<WebGame> getAvailableGames() {
        return service.getAvailableGames()
                .stream()
                .map(WebDomainMapper::toWeb)
                .toList();
    }

    @GetMapping("/{uuid}")
    public WebGame getGame(@PathVariable UUID uuid) {
        DomainGame game = service.getGameByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Game not found"));
        return WebDomainMapper.toWeb(game);
    }

}