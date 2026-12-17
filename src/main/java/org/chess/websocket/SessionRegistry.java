package org.chess.websocket;

import org.chess.websocket.dto.ServerMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Knows which player currently has an open connection, so the server can reach the opponent.
@Component
public class SessionRegistry {

    // Constants
    private static final Logger LOG = LoggerFactory.getLogger(SessionRegistry.class);

    // Fields
    private final Map<String, WebSocketSession> sessionsByUsername = new ConcurrentHashMap<>();
    private final JsonMapper jsonMapper;

    // Constructor: Spring injects the JsonMapper it already uses for the REST API
    public SessionRegistry(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public void add(String username, WebSocketSession session) {
        sessionsByUsername.put(username, session);
    }

    public void remove(String username) {
        sessionsByUsername.remove(username);
    }

    // Sends a message as JSON. Does nothing if that player is not connected right now.
    public void send(String username, ServerMessage message) {
        WebSocketSession session = sessionsByUsername.get(username);

        if (session == null || !session.isOpen()) {
            return;
        }

        try {
            String json = jsonMapper.writeValueAsString(message);
            // A session may not be written to by two threads at the same time,
            // so every write to one connection is serialised here.
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (JacksonException cannotSerialise) {
            LOG.error("Could not turn {} into JSON", message, cannotSerialise);
        } catch (IOException connectionGone) {
            LOG.warn("Could not send to {}", username, connectionGone);
        }
    }
}