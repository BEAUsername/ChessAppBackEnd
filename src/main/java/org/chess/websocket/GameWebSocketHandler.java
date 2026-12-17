package org.chess.websocket;

import org.chess.config.JwtHandshakeWebSockets;
import org.chess.service.ChessService;
import org.chess.websocket.dto.ClientMessage;
import org.chess.websocket.dto.ServerMessage;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

// One instance handles every connection, so it keeps no player state of its own:
// connections live in the SessionRegistry and games live in the ChessService.
@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    // Constants
    private static final Logger LOG = LoggerFactory.getLogger(GameWebSocketHandler.class);

    // Fields
    private final ChessService chessService;
    private final SessionRegistry sessionRegistry;
    private final JsonMapper jsonMapper;

    // Constructor
    public GameWebSocketHandler(ChessService chessService,
                                SessionRegistry sessionRegistry,
                                JsonMapper jsonMapper) {
        this.chessService = chessService;
        this.sessionRegistry = sessionRegistry;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) {
        String username = usernameOf(session);
        LOG.info("WebSocket opened for {}", username);

        sessionRegistry.add(username, session);
        chessService.restoreGame(username);   // back in a game after a refresh
    }

    @Override
    protected void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) {
        String username = usernameOf(session);
        ClientMessage clientMessage;

        try {
            clientMessage = jsonMapper.readValue(message.getPayload(), ClientMessage.class);
        } catch (JacksonException notJson) {
            sessionRegistry.send(username, ServerMessage.error("Could not read that message"));
            return;
        }

        if (clientMessage.type() == null) {
            sessionRegistry.send(username, ServerMessage.error("Message has no type"));
            return;
        }

        switch (clientMessage.type()) {
            case "findMatch" -> chessService.findMatch(username);
            case "move" -> chessService.move(username,
                    clientMessage.fromRow(), clientMessage.fromColumn(),
                    clientMessage.toRow(), clientMessage.toColumn());
            default -> sessionRegistry.send(username,
                    ServerMessage.error("Unknown message type: " + clientMessage.type()));
        }
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session, @NonNull CloseStatus status) {
        String username = usernameOf(session);
        LOG.info("WebSocket closed for {} ({})", username, status);

        sessionRegistry.remove(username);
        chessService.onDisconnect(username);
    }

    // The username the handshake interceptor stored on this connection
    public static String usernameOf(WebSocketSession session) {
        return (String) session.getAttributes().get(JwtHandshakeWebSockets.USERNAME_ATTRIBUTE);
    }
}