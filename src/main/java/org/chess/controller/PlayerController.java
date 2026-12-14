package org.chess.controller;

import org.chess.controller.dtoResponse.PlayerPageResponse;
import org.chess.controller.dtoResponse.PlayerResponse;
import org.chess.service.PlayerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/players")
class PlayerController {

    private final PlayerService playerService;

    PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public PlayerPageResponse getPlayers(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", required = false) Integer size) {
        return playerService.getPlayerPage(username, page, size);
    }

    @GetMapping("/{username}")
    public PlayerResponse getPlayer(@PathVariable("username") String username) {
        return playerService.getPlayerByUsername(username);
    }
}