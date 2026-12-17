package org.chess.service;

import org.chess.model.ChessGame;
import org.chess.websocket.SessionRegistry;
import org.chess.websocket.dto.ServerMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// Holds the waiting queue and the running games. One instance for the whole application.
@Service
public class ChessService {

    // Fields
    private final Deque<String> waitingPlayers = new ArrayDeque<>();
    private final Map<String, ChessGame> gamesById = new ConcurrentHashMap<>();
    private final Map<String, String> gameIdByPlayer = new ConcurrentHashMap<>();
    private final SessionRegistry sessionRegistry;

    // Constructor
    public ChessService(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
    }

    // Called when a player reconnects: if they were already in a game, give it back.
    public void restoreGame(String username) {
        ChessGame game = currentGameOf(username);

        if (game != null) {
            sendMatched(username, game);
            sendState(username, game);
        }
    }

    public void findMatch(String username) {
        ChessGame runningGame = currentGameOf(username);

        if (runningGame != null) {
            sendMatched(username, runningGame);
            sendState(username, runningGame);
            return;
        }

        String opponent;

        // Checking the queue and changing it must happen as one step. Without this block two
        // players could both see an empty queue, both join it, and never be matched.
        synchronized (waitingPlayers) {
            waitingPlayers.remove(username);   // never queue the same player twice
            opponent = waitingPlayers.poll();  // null when nobody is waiting

            if (opponent == null) {
                waitingPlayers.add(username);
            }
        }

        if (opponent == null) {
            sessionRegistry.send(username, ServerMessage.waiting());
            return;
        }

        createGame(opponent, username);
    }

    // A move always goes through the server: the browser only asks, the game decides.
    public void move(String username, Integer fromRow, Integer fromColumn, Integer toRow, Integer toColumn) {
        ChessGame game = currentGameOf(username);

        if (game == null) {
            sessionRegistry.send(username, ServerMessage.error("You are not in a game"));
            return;
        }

        if (fromRow == null || fromColumn == null || toRow == null || toColumn == null) {
            sessionRegistry.send(username, ServerMessage.error("Move is missing coordinates"));
            return;
        }

        boolean allowed = game.movePawn(game.colorOf(username), fromRow, fromColumn, toRow, toColumn);

        if (!allowed) {
            sessionRegistry.send(username, ServerMessage.error("That move is not allowed"));
            return;
        }

        // Both players see the same new board
        sendState(username, game);
        sendState(game.opponentOf(username), game);
    }

    // The player who was waiting gets white
    private void createGame(String whitePlayer, String blackPlayer) {
        String gameId = UUID.randomUUID().toString();
        ChessGame game = new ChessGame(gameId, whitePlayer, blackPlayer);

        gamesById.put(gameId, game);
        gameIdByPlayer.put(whitePlayer, gameId);
        gameIdByPlayer.put(blackPlayer, gameId);

        sendMatched(whitePlayer, game);
        sendMatched(blackPlayer, game);
        sendState(whitePlayer, game);
        sendState(blackPlayer, game);
    }

    private void sendMatched(String username, ChessGame game) {
        sessionRegistry.send(username, ServerMessage.matched(
                game.getGameId(),
                game.colorOf(username).name(),
                game.opponentOf(username)));
    }

    // Both players always get the same board, straight from the server
    private void sendState(String username, ChessGame game) {
        sessionRegistry.send(username, ServerMessage.state(
                game.getBoard(),
                game.getTurn().name()));
    }

    public ChessGame currentGameOf(String username) {
        String gameId = gameIdByPlayer.get(username);
        return gameId == null ? null : gamesById.get(gameId);
    }

    // The connection is gone, but a running game is not: only the queue is cleaned up.
    public void onDisconnect(String username) {
        synchronized (waitingPlayers) {
            waitingPlayers.remove(username);
        }
    }
}