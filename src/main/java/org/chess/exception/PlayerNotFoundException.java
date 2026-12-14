package org.chess.exception;

public class PlayerNotFoundException extends RuntimeException {

    // constructor: not found by username
    public PlayerNotFoundException(String username) {
        super("Player " + username + " was not found");
    }
}