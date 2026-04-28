package web.controller;

import domain.model.DomainUser;
import domain.service.UserService;
import org.springframework.web.bind.annotation.*;
import web.model.WebUser;

import java.util.UUID;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{uuid}")
    public WebUser getUser(@PathVariable UUID uuid) {
        DomainUser user = userService.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new WebUser(
                user.getUuid(),
                user.getLogin()
        );
    }
}