package org.chess.websocket;

import org.chess.service.ChessService;
import org.chess.websocket.dto.ServerMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameWebSocketHandlerTest {

    private static final String USERNAME = "WhitePlayer";

    @Mock
    private ChessService chessService;

    @Mock
    private SessionRegistry sessionRegistry;

    @Mock
    private WebSocketSession session;

    private GameWebSocketHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GameWebSocketHandler(chessService, sessionRegistry, JsonMapper.builder().build());
        when(session.getAttributes()).thenReturn(Map.of("username", USERNAME));
    }

    // opening and closing

    @Test
    void afterConnectionEstablished_remembersTheConnection() {
        // Arrange

        // Act
        handler.afterConnectionEstablished(session);

        // Assert
        verify(sessionRegistry).add(USERNAME, session);
    }

    @Test
    void afterConnectionEstablished_givesBackARunningGame() {
        // Arrange

        // Act
        handler.afterConnectionEstablished(session);

        // Assert
        verify(chessService).restoreGame(USERNAME);
    }

    @Test
    void afterConnectionClosed_forgetsTheConnection() {
        // Arrange

        // Act
        handler.afterConnectionClosed(session, CloseStatus.NORMAL);

        // Assert
        verify(sessionRegistry).remove(USERNAME);
    }

    @Test
    void afterConnectionClosed_takesThePlayerOutOfTheQueue() {
        // Arrange

        // Act
        handler.afterConnectionClosed(session, CloseStatus.NORMAL);

        // Assert
        verify(chessService).onDisconnect(USERNAME);
    }

    // incoming messages

    @Test
    void handleTextMessage_withFindMatch_asksTheServiceForAMatch() {
        // Arrange
        TextMessage message = new TextMessage("{\"type\":\"findMatch\"}");

        // Act
        handler.handleTextMessage(session, message);

        // Assert
        verify(chessService).findMatch(USERNAME);
    }

    @Test
    void handleTextMessage_withAMove_passesTheCoordinatesOn() {
        // Arrange
        TextMessage message = new TextMessage(
                "{\"type\":\"move\",\"fromRow\":6,\"fromColumn\":4,\"toRow\":5,\"toColumn\":4}");

        // Act
        handler.handleTextMessage(session, message);

        // Assert
        verify(chessService).move(USERNAME, 6, 4, 5, 4);
    }

    @Test
    void handleTextMessage_withAnUnknownType_sendsAnError() {
        // Arrange
        TextMessage message = new TextMessage("{\"type\":\"dance\"}");

        // Act
        handler.handleTextMessage(session, message);

        // Assert
        verify(sessionRegistry).send(USERNAME, ServerMessage.error("Unknown message type: dance"));
    }

    @Test
    void handleTextMessage_withoutAType_sendsAnError() {
        // Arrange
        TextMessage message = new TextMessage("{}");

        // Act
        handler.handleTextMessage(session, message);

        // Assert
        verify(sessionRegistry).send(USERNAME, ServerMessage.error("Message has no type"));
    }

    @Test
    void handleTextMessage_withTextThatIsNotJson_sendsAnError() {
        // Arrange
        TextMessage message = new TextMessage("this is not json");

        // Act
        handler.handleTextMessage(session, message);

        // Assert
        verify(sessionRegistry).send(USERNAME, ServerMessage.error("Could not read that message"));
    }
}