package org.chess.service;

import org.chess.model.ChessGame;
import org.chess.model.PlayerColor;
import org.chess.websocket.SessionRegistry;
import org.chess.websocket.dto.ServerMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChessServiceTest {

    // The first player to join the queue becomes white, the second black
    private static final String FIRST_PLAYER = "WhitePlayer";
    private static final String SECOND_PLAYER = "BlackPlayer";

    @Mock
    private SessionRegistry sessionRegistry;

    private ChessService chessService;

    @BeforeEach
    void setUp() {
        chessService = new ChessService(sessionRegistry);
    }

    // matchmaking

    @Test
    void findMatch_withNobodyElseWaiting_tellsThePlayerToWait() {
        // Arrange

        // Act
        chessService.findMatch(FIRST_PLAYER);

        // Assert
        verify(sessionRegistry).send(FIRST_PLAYER, ServerMessage.waiting());
    }

    @Test
    void findMatch_withNobodyElseWaiting_doesNotStartAGame() {
        // Arrange

        // Act
        chessService.findMatch(FIRST_PLAYER);

        // Assert
        assertNull(chessService.currentGameOf(FIRST_PLAYER));
    }

    @Test
    void findMatch_withSomeoneWaiting_putsBothPlayersInTheSameGame() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);

        // Act
        chessService.findMatch(SECOND_PLAYER);

        // Assert
        assertEquals(chessService.currentGameOf(FIRST_PLAYER), chessService.currentGameOf(SECOND_PLAYER));
    }

    @Test
    void findMatch_withSomeoneWaiting_makesTheWaitingPlayerWhite() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);

        // Act
        chessService.findMatch(SECOND_PLAYER);

        // Assert
        ChessGame game = chessService.currentGameOf(FIRST_PLAYER);
        assertEquals(PlayerColor.WHITE, game.colorOf(FIRST_PLAYER));
    }

    @Test
    void findMatch_withSomeoneWaiting_makesTheSecondPlayerBlack() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);

        // Act
        chessService.findMatch(SECOND_PLAYER);

        // Assert
        ChessGame game = chessService.currentGameOf(SECOND_PLAYER);
        assertEquals(PlayerColor.BLACK, game.colorOf(SECOND_PLAYER));
    }

    @Test
    void findMatch_twiceByTheSamePlayer_doesNotMatchThemWithThemselves() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);

        // Act
        chessService.findMatch(FIRST_PLAYER);

        // Assert
        assertNull(chessService.currentGameOf(FIRST_PLAYER));
    }

    @Test
    void findMatch_whenYouAreAlreadyInAGame_sendsThatGameBack() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);
        chessService.findMatch(SECOND_PLAYER);
        clearInvocations(sessionRegistry);

        // Act
        chessService.findMatch(FIRST_PLAYER);

        // Assert
        verify(sessionRegistry).send(eq(FIRST_PLAYER), argThat(message -> "matched".equals(message.type())));
    }

    // reconnecting

    @Test
    void restoreGame_afterAReconnect_sendsTheGameBack() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);
        chessService.findMatch(SECOND_PLAYER);
        clearInvocations(sessionRegistry);

        // Act
        chessService.restoreGame(FIRST_PLAYER);

        // Assert
        verify(sessionRegistry).send(eq(FIRST_PLAYER), argThat(message -> "matched".equals(message.type())));
    }

    @Test
    void restoreGame_whenYouAreNotInAGame_sendsNothing() {
        // Arrange

        // Act
        chessService.restoreGame(FIRST_PLAYER);

        // Assert
        verifyNoInteractions(sessionRegistry);
    }

    // disconnecting

    @Test
    void onDisconnect_takesThePlayerOutOfTheQueue() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);
        chessService.onDisconnect(FIRST_PLAYER);

        // Act
        chessService.findMatch(SECOND_PLAYER);

        // Assert
        assertNull(chessService.currentGameOf(SECOND_PLAYER));
    }

    @Test
    void onDisconnect_leavesARunningGameAlone() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);
        chessService.findMatch(SECOND_PLAYER);

        // Act
        chessService.onDisconnect(FIRST_PLAYER);

        // Assert
        assertNotNull(chessService.currentGameOf(FIRST_PLAYER));
    }

    // moving

    @Test
    void move_withALegalMove_sendsTheNewBoardToBothPlayers() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);
        chessService.findMatch(SECOND_PLAYER);
        clearInvocations(sessionRegistry);

        // Act
        chessService.move(FIRST_PLAYER, 6, 4, 5, 4);

        // Assert
        verify(sessionRegistry).send(eq(FIRST_PLAYER), argThat(message -> "state".equals(message.type())));
        verify(sessionRegistry).send(eq(SECOND_PLAYER), argThat(message -> "state".equals(message.type())));
    }

    @Test
    void move_whenItIsNotYourTurn_sendsAnError() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);
        chessService.findMatch(SECOND_PLAYER);
        clearInvocations(sessionRegistry);

        // Act
        chessService.move(SECOND_PLAYER, 1, 0, 2, 0);

        // Assert
        verify(sessionRegistry).send(SECOND_PLAYER, ServerMessage.error("That move is not allowed"));
    }

    @Test
    void move_whenYouAreNotInAGame_sendsAnError() {
        // Arrange

        // Act
        chessService.move(FIRST_PLAYER, 6, 4, 5, 4);

        // Assert
        verify(sessionRegistry).send(FIRST_PLAYER, ServerMessage.error("You are not in a game"));
    }

    @Test
    void move_withoutCoordinates_sendsAnError() {
        // Arrange
        chessService.findMatch(FIRST_PLAYER);
        chessService.findMatch(SECOND_PLAYER);
        clearInvocations(sessionRegistry);

        // Act
        chessService.move(FIRST_PLAYER, 6, 4, null, 4);

        // Assert
        verify(sessionRegistry).send(FIRST_PLAYER, ServerMessage.error("Move is missing coordinates"));
    }
}