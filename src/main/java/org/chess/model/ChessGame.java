package org.chess.model;

import java.util.ArrayList;
import java.util.List;

// One game between two players.
// The board has 8 rows and 8 columns. Row 0 is the top (black), row 7 the bottom (white).
public class ChessGame {

    // Constants
    public static final int SIZE = 8;

    private static final int BLACK_PAWN_ROW = 1;
    private static final int WHITE_PAWN_ROW = 6;

    // Fields
    private final String gameId;
    private final String whitePlayer;
    private final String blackPlayer;
    private final Square[][] board = new Square[SIZE][SIZE];
    private PlayerColor turn = PlayerColor.WHITE;

    // Constructor
    public ChessGame(String gameId, String whitePlayer, String blackPlayer) {
        this.gameId = gameId;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        setUpBoard();
    }

    // Fill every square with EMPTY, then put one row of pawns on each side
    private void setUpBoard() {
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                board[row][column] = Square.EMPTY;
            }
        }

        for (int column = 0; column < SIZE; column++) {
            board[BLACK_PAWN_ROW][column] = Square.BLACK_PAWN;
            board[WHITE_PAWN_ROW][column] = Square.WHITE_PAWN;
        }
    }

    // Moves a pawn one square forward. Returns false when the move is not allowed.
    // synchronized: reading the board and changing it must happen as one step, because
    // both players reach this object from their own thread.
    public synchronized boolean movePawn(PlayerColor mover,
                                         int fromRow, int fromColumn,
                                         int toRow, int toColumn) {
        if (mover != turn) {
            return false;
        }
        if (isOutsideBoard(fromRow) || isOutsideBoard(fromColumn)
                || isOutsideBoard(toRow) || isOutsideBoard(toColumn)) {
            return false;
        }
        if (board[fromRow][fromColumn] != pawnOf(mover)) {
            return false;
        }
        if (board[toRow][toColumn] != Square.EMPTY) {
            return false;
        }
        if (fromColumn != toColumn) {
            return false;
        }
        if (toRow - fromRow != forwardStep(mover)) {
            return false;
        }

        board[toRow][toColumn] = board[fromRow][fromColumn];
        board[fromRow][fromColumn] = Square.EMPTY;
        turn = (mover == PlayerColor.WHITE) ? PlayerColor.BLACK : PlayerColor.WHITE;
        return true;
    }

    private boolean isOutsideBoard(int index) {
        return index < 0 || index >= SIZE;
    }

    private Square pawnOf(PlayerColor color) {
        return color == PlayerColor.WHITE ? Square.WHITE_PAWN : Square.BLACK_PAWN;
    }

    // White sits at the bottom and moves up, so its row number goes down
    private int forwardStep(PlayerColor color) {
        return color == PlayerColor.WHITE ? -1 : 1;
    }

    // A read-only copy: callers can look at the board but not change it
    public synchronized List<List<Square>> getBoard() {
        List<List<Square>> rows = new ArrayList<>(SIZE);
        for (Square[] row : board) {
            rows.add(List.of(row));
        }
        return rows;
    }

    public synchronized PlayerColor getTurn() {
        return turn;
    }

    public String getGameId() {
        return gameId;
    }

    // Which side this player is on
    public PlayerColor colorOf(String username) {
        if (whitePlayer.equals(username)) {
            return PlayerColor.WHITE;
        }
        if (blackPlayer.equals(username)) {
            return PlayerColor.BLACK;
        }
        throw new IllegalArgumentException(username + " is not in this game");
    }

    // The other player, so the server knows who to notify
    public String opponentOf(String username) {
        return whitePlayer.equals(username) ? blackPlayer : whitePlayer;
    }
}