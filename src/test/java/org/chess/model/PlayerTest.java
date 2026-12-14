package org.chess.service;

import org.chess.controller.dtoResponse.PlayerResponse;
import org.chess.exception.PlayerNotFoundException;
import org.chess.interfaces.PlayerRepository;
import org.chess.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    private static final LocalDate CREATION_DATE = LocalDate.of(2026, 3, 2);
    private static final Player NARUTO = new Player(1, "Naruto", CREATION_DATE, 8, 5, 1);

    @Mock
    private PlayerRepository playerRepository;

    private PlayerService playerService;

    @BeforeEach
    void setUp() {
        playerService = new PlayerService(playerRepository);
    }

    // getPlayerByUsername

    @Test
    void getPlayerByUsername_withExistingUsername_returnsThatPlayer() {
        // Arrange
        when(playerRepository.findByUsername("Naruto")).thenReturn(Optional.of(NARUTO));

        // Act
        PlayerResponse response = playerService.getPlayerByUsername("Naruto");

        // Assert
        assertEquals(1, response.id());
        assertEquals("Naruto", response.username());
    }

    @Test
    void getPlayerByUsername_withUnknownUsername_throwsPlayerNotFoundException() {
        // Arrange
        when(playerRepository.findByUsername("Nobody")).thenReturn(Optional.empty());

        // Act
        Executable getPlayer = () -> playerService.getPlayerByUsername("Nobody");

        // Assert
        assertThrows(PlayerNotFoundException.class, getPlayer);
    }
}