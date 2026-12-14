package org.chess.service;

import org.chess.controller.dtoResponse.PlayerPageResponse;
import org.chess.controller.dtoResponse.PlayerResponse;
import org.chess.exception.PlayerNotFoundException;
import org.chess.interfaces.PlayerRepository;
import org.chess.model.Player;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PlayerService {

    // Constants
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    // Fields
    private final PlayerRepository playerRepository;

    // Constructor: Spring injects a PlayerRepository here
    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    // Public methods
    public PlayerPageResponse getPlayerPage(String usernameSearch, int page, Integer size) {
        String text = escapeWildcards(cleanSearch(usernameSearch));
        int pageSize = cleanSize(size);

        int totalElements = playerRepository.countByUsernameContaining(text);
        int totalPages = (totalElements + pageSize - 1) / pageSize;
        int safePage = Math.max(0, Math.min(page, totalPages - 1));
        int offset = safePage * pageSize;

        List<Player> players = playerRepository.findPage(text, pageSize, offset);
        return new PlayerPageResponse(toResponses(players), safePage, pageSize, totalElements, totalPages);
    }

    public PlayerResponse getPlayerByUsername(String username) {
        Optional<Player> player = playerRepository.findByUsername(username);
        if (player.isEmpty()) {
            throw new PlayerNotFoundException(username);
        }
        return PlayerResponse.fromPlayer(player.get());
    }

    // Private helpers
    private String cleanSearch(String usernameSearch) {
        if (usernameSearch == null) {
            return "";
        }
        return usernameSearch.trim();
    }

    // A typed % or _ should be searched for literally, not used as a LIKE wildcard
    private String escapeWildcards(String text) {
        return text
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }

    // No size asked for means the default; anything bigger than the maximum is cut down to it
    private int cleanSize(Integer size) {
        if (size == null || size < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(size, MAX_PAGE_SIZE);
    }

    private List<PlayerResponse> toResponses(List<Player> players) {
        List<PlayerResponse> responses = new ArrayList<>();
        for (Player player : players) {
            responses.add(PlayerResponse.fromPlayer(player));
        }
        return List.copyOf(responses);
    }
}