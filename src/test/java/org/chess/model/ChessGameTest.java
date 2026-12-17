package org.chess.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChessGameTest {

    private static final String GAME_ID = "game-1";
    private static final String WHITE_PLAYER = "WhitePlayer";
    private static final String BLACK_PLAYER = "BlackPlayer";

    private ChessGame game;

    @BeforeEach
    void setUp() {
        game = new ChessGame(GAME_ID, WHITE_PLAYER, BLACK_PLAYER);
    }

    // starting position

    @Test
    void constructor_putsBlackPawnsOnRowOne() {
        // Arrange
        int blackPawnRow = 1;

        // Act
        Square square = game.getBoard().get(blackPawnRow).getFirst();

        // Assert
        assertEquals(Square.BLACK_PAWN, square);
    }

    @Test
    void constructor_putsWhitePawnsOnRowSix() {
        // Arrange
        int whitePawnRow = 6;

        // Act
        Square square = game.getBoard().get(whitePawnRow).getFirst();

        // Assert
        assertEquals(Square.WHITE_PAWN, square);
    }

    @Test
    void constructor_leavesTheMiddleOfTheBoardEmpty() {
        // Arrange
        int emptyRow = 4;

        // Act
        Square square = game.getBoard().get(emptyRow).getFirst();

        // Assert
        assertEquals(Square.EMPTY, square);
    }

    @Test
    void constructor_startsWithWhiteToMove() {
        // Arrange

        // Act
        PlayerColor turn = game.getTurn();

        // Assert
        assertEquals(PlayerColor.WHITE, turn);
    }

    // a legal move

    @Test
    void movePawn_oneSquareForward_isAllowed() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 6, 4, 5, 4);

        // Assert
        assertTrue(allowed);
    }

    @Test
    void movePawn_oneSquareForward_emptiesTheSquareItLeft() {
        // Arrange

        // Act
        game.movePawn(PlayerColor.WHITE, 6, 4, 5, 4);

        // Assert
        assertEquals(Square.EMPTY, game.getBoard().get(6).get(4));
    }

    @Test
    void movePawn_oneSquareForward_fillsTheSquareItMovedTo() {
        // Arrange

        // Act
        game.movePawn(PlayerColor.WHITE, 6, 4, 5, 4);

        // Assert
        assertEquals(Square.WHITE_PAWN, game.getBoard().get(5).get(4));
    }

    @Test
    void movePawn_oneSquareForward_givesTheTurnToTheOtherPlayer() {
        // Arrange

        // Act
        game.movePawn(PlayerColor.WHITE, 6, 4, 5, 4);

        // Assert
        assertEquals(PlayerColor.BLACK, game.getTurn());
    }

    @Test
    void movePawn_blackMovesDownTheBoard_isAllowed() {
        // Arrange
        game.movePawn(PlayerColor.WHITE, 6, 4, 5, 4);

        // Act
        boolean allowed = game.movePawn(PlayerColor.BLACK, 1, 0, 2, 0);

        // Assert
        assertTrue(allowed);
    }

    // moves that are not allowed

    @Test
    void movePawn_whenItIsNotYourTurn_isRefused() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.BLACK, 1, 0, 2, 0);

        // Assert
        assertFalse(allowed);
    }

    @Test
    void movePawn_whenItIsNotYourTurn_leavesTheBoardAlone() {
        // Arrange

        // Act
        game.movePawn(PlayerColor.BLACK, 1, 0, 2, 0);

        // Assert
        assertEquals(Square.BLACK_PAWN, game.getBoard().get(1).getFirst());
    }

    @Test
    void movePawn_twoSquaresForward_isRefused() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 6, 4, 4, 4);

        // Assert
        assertFalse(allowed);
    }

    @Test
    void movePawn_backwards_isRefused() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 6, 4, 7, 4);

        // Assert
        assertFalse(allowed);
    }

    @Test
    void movePawn_sideways_isRefused() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 6, 4, 5, 5);

        // Assert
        assertFalse(allowed);
    }

    @Test
    void movePawn_withAPawnThatIsNotYours_isRefused() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 1, 0, 2, 0);

        // Assert
        assertFalse(allowed);
    }

    @Test
    void movePawn_fromAnEmptySquare_isRefused() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 4, 4, 3, 4);

        // Assert
        assertFalse(allowed);
    }

    @Test
    void movePawn_outsideTheBoard_isRefused() {
        // Arrange

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 6, 4, 5, 8);

        // Assert
        assertFalse(allowed);
    }

    @Test
    void movePawn_ontoAnOccupiedSquare_isRefused() {
        // Arrange: walk both pawns up column 0 until they stand face to face
        game.movePawn(PlayerColor.WHITE, 6, 0, 5, 0);
        game.movePawn(PlayerColor.BLACK, 1, 0, 2, 0);
        game.movePawn(PlayerColor.WHITE, 5, 0, 4, 0);
        game.movePawn(PlayerColor.BLACK, 2, 0, 3, 0);

        // Act
        boolean allowed = game.movePawn(PlayerColor.WHITE, 4, 0, 3, 0);

        // Assert
        assertFalse(allowed);
    }

    // players

    @Test
    void colorOf_withTheWhitePlayer_returnsWhite() {
        // Arrange

        // Act
        PlayerColor color = game.colorOf(WHITE_PLAYER);

        // Assert
        assertEquals(PlayerColor.WHITE, color);
    }

    @Test
    void colorOf_withSomeoneWhoIsNotPlaying_throwsException() {
        // Arrange
        String stranger = "Outsider";

        // Act
        Executable colorOfStranger = () -> game.colorOf(stranger);

        // Assert
        assertThrows(IllegalArgumentException.class, colorOfStranger);
    }

    @Test
    void opponentOf_withTheWhitePlayer_returnsTheBlackPlayer() {
        // Arrange

        // Act
        String opponent = game.opponentOf(WHITE_PLAYER);

        // Assert
        assertEquals(BLACK_PLAYER, opponent);
    }
}