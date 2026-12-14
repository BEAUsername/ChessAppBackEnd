package org.chess.service;

import org.chess.controller.dtoResponse.PlayerPageResponse;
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
import java.util.List;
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

    // getPlayerPage

    @Test
    void getPlayerPage_withManyPlayers_isNotCappedAtFivePages() {
        // Arrange: 500 players = 25 pages of 20
        when(playerRepository.countByUsernameContaining("")).thenReturn(500);
        when(playerRepository.findPage("", 20, 0)).thenReturn(List.of(NARUTO));

        // Act
        PlayerPageResponse response = playerService.getPlayerPage("", 0, null);

        // Assert
        assertEquals(20, response.size());
        assertEquals(25, response.totalPages());
        assertEquals(500, response.totalElements());
    }

    @Test
    void getPlayerPage_secondPage_asksRepositoryForOffsetTwenty() {
        // Arrange: 45 players = 3 pages of 20
        when(playerRepository.countByUsernameContaining("")).thenReturn(45);
        when(playerRepository.findPage("", 20, 20)).thenReturn(List.of(NARUTO));

        // Act
        PlayerPageResponse response = playerService.getPlayerPage("", 1, null);

        // Assert
        assertEquals(1, response.page());
        assertEquals(3, response.totalPages());
        verify(playerRepository).findPage("", 20, 20);
    }

    @Test
    void getPlayerPage_withPageAfterLastPage_returnsLastPage() {
        // Arrange: 45 players = pages 0, 1, 2
        when(playerRepository.countByUsernameContaining("")).thenReturn(45);
        when(playerRepository.findPage("", 20, 40)).thenReturn(List.of(NARUTO));

        // Act
        PlayerPageResponse response = playerService.getPlayerPage(null, 10, null);

        // Assert
        assertEquals(2, response.page());
    }

    @Test
    void getPlayerPage_withSpacesAroundSearch_searchesTrimmedText() {
        // Arrange
        when(playerRepository.countByUsernameContaining("naru")).thenReturn(1);
        when(playerRepository.findPage("naru", 20, 0)).thenReturn(List.of(NARUTO));

        // Act
        playerService.getPlayerPage("  naru  ", 0, null);

        // Assert
        verify(playerRepository).findPage("naru", 20, 0);
    }

    @Test
    void getPlayerPage_withSize_usesThatPageSize() {
        // Arrange: 45 players in pages of 5 = 9 pages
        when(playerRepository.countByUsernameContaining("")).thenReturn(45);
        when(playerRepository.findPage("", 5, 5)).thenReturn(List.of(NARUTO));

        // Act
        PlayerPageResponse response = playerService.getPlayerPage("", 1, 5);

        // Assert
        assertEquals(5, response.size());
        assertEquals(9, response.totalPages());
        verify(playerRepository).findPage("", 5, 5);
    }

    @Test
    void getPlayerPage_withHugeSize_capsAtOneHundred() {
        // Arrange
        when(playerRepository.countByUsernameContaining("")).thenReturn(500);
        when(playerRepository.findPage("", 100, 0)).thenReturn(List.of(NARUTO));

        // Act
        PlayerPageResponse response = playerService.getPlayerPage("", 0, 1000);

        // Assert
        assertEquals(100, response.size());
        assertEquals(5, response.totalPages());
    }
}