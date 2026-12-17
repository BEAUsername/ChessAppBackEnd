package org.chess.websocket;

import org.chess.websocket.dto.ServerMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SessionRegistryTest {

    private static final String USERNAME = "WhitePlayer";

    @Mock
    private WebSocketSession session;

    private SessionRegistry sessionRegistry;

    @BeforeEach
    void setUp() {
        sessionRegistry = new SessionRegistry(JsonMapper.builder().build());
    }

    @Test
    void send_toAConnectedPlayer_writesTheMessageAsJson() throws IOException {
        // Arrange
        when(session.isOpen()).thenReturn(true);
        sessionRegistry.add(USERNAME, session);

        // Act
        sessionRegistry.send(USERNAME, ServerMessage.waiting());

        // Assert
        ArgumentCaptor<TextMessage> sent = ArgumentCaptor.forClass(TextMessage.class);
        verify(session).sendMessage(sent.capture());
        assertEquals("{\"type\":\"waiting\"}", sent.getValue().getPayload());
    }

    @Test
    void send_toSomeoneWhoIsNotConnected_doesNothing() {
        // Arrange
        String unknownPlayer = "Outsider";

        // Act
        sessionRegistry.send(unknownPlayer, ServerMessage.waiting());

        // Assert
        verifyNoInteractions(session);
    }

    @Test
    void send_toAClosedConnection_doesNothing() throws IOException {
        // Arrange
        when(session.isOpen()).thenReturn(false);
        sessionRegistry.add(USERNAME, session);

        // Act
        sessionRegistry.send(USERNAME, ServerMessage.waiting());

        // Assert
        verify(session, never()).sendMessage(any());
    }

    @Test
    void remove_afterTheConnectionClosed_stopsMessagesFromBeingSent() throws IOException {
        // Arrange
        sessionRegistry.add(USERNAME, session);
        sessionRegistry.remove(USERNAME);

        // Act
        sessionRegistry.send(USERNAME, ServerMessage.waiting());

        // Assert
        verify(session, never()).sendMessage(any());
    }
}