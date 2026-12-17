package org.chess.websocket.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.chess.model.Square;

import java.util.List;

// A message going to the browser. Fields that are null are left out of the JSON,
// so a "waiting" message is just {"type":"waiting"}.
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ServerMessage(String type,
                            String gameId,
                            String color,
                            String opponent,
                            String message,
                            List<List<Square>> board,
                            String turn) {

    public static ServerMessage waiting() {
        return new ServerMessage("waiting", null, null, null, null, null, null);
    }

    public static ServerMessage matched(String gameId, String color, String opponent) {
        return new ServerMessage("matched", gameId, color, opponent, null, null, null);
    }

    public static ServerMessage state(List<List<Square>> board, String turn) {
        return new ServerMessage("state", null, null, null, null, board, turn);
    }

    public static ServerMessage error(String message) {
        return new ServerMessage("error", null, null, null, message, null, null);
    }
}