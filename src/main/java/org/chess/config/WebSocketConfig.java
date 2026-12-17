package org.chess.config;

import org.chess.websocket.GameWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

// Maps the URL /ws/game to the handler, and runs the token check during the handshake
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    // Fields
    private final GameWebSocketHandler gameWebSocketHandler;
    private final JwtHandshakeWebSockets jwtHandshakeWebSockets;

    // Constructor
    public WebSocketConfig(GameWebSocketHandler gameWebSocketHandler,
                           JwtHandshakeWebSockets jwtHandshakeWebSockets) {
        this.gameWebSocketHandler = gameWebSocketHandler;
        this.jwtHandshakeWebSockets = jwtHandshakeWebSockets;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(gameWebSocketHandler, "/ws/game")
                .addInterceptors(jwtHandshakeWebSockets)
                .setAllowedOrigins("*");
    }
}