package org.chess.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

// Runs once per connection, during the HTTP handshake that opens the WebSocket.
// The browser cannot send an Authorization header here, so the token travels as ?token=...
@Component
public class JwtHandshakeWebSockets implements HandshakeInterceptor {

    // Constants
    public static final String USERNAME_ATTRIBUTE = "username";
    private static final String TOKEN_PARAMETER = "token";

    // Fields
    private final JwtDecoder jwtDecoder;

    // Constructor: Spring injects the same JwtDecoder the REST API uses
    public JwtHandshakeWebSockets(JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
    }

    // Returning false refuses the upgrade, so the browser never gets a WebSocket
    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   ServerHttpResponse response,
                                   WebSocketHandler handler,
                                   Map<String, Object> attributes) {
        String token = readToken(request);

        if (token == null || token.isBlank()) {
            return false;
        }

        try {
            Jwt jwt = jwtDecoder.decode(token);
            // Everything put in here stays available for the whole connection
            attributes.put(USERNAME_ATTRIBUTE, jwt.getSubject());
            return true;
        } catch (JwtException invalidToken) {
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request,
                               ServerHttpResponse response,
                               WebSocketHandler handler,
                               Exception exception) {
        // Nothing to do after the upgrade
    }

    private String readToken(ServerHttpRequest request) {
        if (request instanceof ServletServerHttpRequest servletRequest) {
            return servletRequest.getServletRequest().getParameter(TOKEN_PARAMETER);
        }
        return null;
    }
}