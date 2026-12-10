package com.aquashare.websocket;

import com.aquashare.security.CustomUserDetails;
import com.aquashare.security.CustomUserDetailsService;
import com.aquashare.security.JwtTokenProvider;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class WebSocketAuthChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider jwtTokenProvider;
    private final CustomUserDetailsService userDetailsService;

    public WebSocketAuthChannelInterceptor(JwtTokenProvider jwtTokenProvider,
                                           CustomUserDetailsService userDetailsService) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader("Authorization");
            if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtTokenProvider.validateToken(token)) {
                    Long userId = jwtTokenProvider.getUserIdFromToken(token);
                    CustomUserDetails userDetails = userDetailsService.loadUserById(userId);
                    UsernamePasswordAuthenticationToken user = new UsernamePasswordAuthenticationToken(
                            userDetails.getEmail(), null, userDetails.getAuthorities());
                    accessor.setUser(user);
                } else {
                    throw new AccessDeniedException("Invalid WebSocket JWT token");
                }
            } else {
                throw new AccessDeniedException("Missing WebSocket Authorization token");
            }
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            String destination = accessor.getDestination();
            if (accessor.getUser() == null) {
                throw new AccessDeniedException("Unauthenticated WebSocket subscription");
            }
            // Prevent cross-user topic snooping
            if (destination != null && destination.startsWith("/topic/user-")) {
                throw new AccessDeniedException("Cross-user subscriptions are not permitted; use /user/queue/notifications");
            }
        }
        return message;
    }
}
