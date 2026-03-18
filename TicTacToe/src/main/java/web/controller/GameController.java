package web.controller;

import datasource.service.GameServiceImpl;
import domain.model.DomainGame;
import org.springframework.web.bind.annotation.*;
import web.mapper.WebDomainMapper;
import web.model.WebGame;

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
}