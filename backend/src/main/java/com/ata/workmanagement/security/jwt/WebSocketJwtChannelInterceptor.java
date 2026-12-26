package com.ata.workmanagement.security.jwt;

import io.jsonwebtoken.Claims;
import java.util.Collection;
import java.util.List;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class WebSocketJwtChannelInterceptor implements ChannelInterceptor {

	private static final String NOTIFICATION_SUBSCRIPTION = "/user/queue/notifications";
	private final JwtService jwtService;

	public WebSocketJwtChannelInterceptor(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	public Message<?> preSend(Message<?> message, MessageChannel channel) {
		StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
		if (accessor == null || accessor.getCommand() == null) {
			return message;
		}
		if (accessor.getCommand() == StompCommand.CONNECT) {
			authenticate(accessor);
			return message;
		}
		if (accessor.getUser() == null) {
			throw new MessageDeliveryException("STOMP connection is not authenticated");
		}
		if (accessor.getCommand() == StompCommand.SUBSCRIBE
				&& !NOTIFICATION_SUBSCRIPTION.equals(accessor.getDestination())) {
			throw new MessageDeliveryException("Subscription destination is not allowed");
		}
		if (accessor.getCommand() == StompCommand.SEND) {
			throw new MessageDeliveryException("Client messages are not supported");
		}
		return message;
	}

	private void authenticate(StompHeaderAccessor accessor) {
		String authorization = accessor.getFirstNativeHeader("Authorization");
		if (authorization == null || !authorization.startsWith("Bearer ")) {
			throw new MessageDeliveryException("Bearer token is required");
		}
		try {
			Claims claims = jwtService.parseClaims(authorization.substring(7));
			List<?> roles = claims.get("roles", List.class);
			Collection<SimpleGrantedAuthority> authorities = roles == null ? List.of()
					: roles.stream().map(String::valueOf).map(role -> new SimpleGrantedAuthority("ROLE_" + role)).toList();
			accessor.setUser(new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities));
		} catch (RuntimeException exception) {
			throw new MessageDeliveryException("Bearer token is invalid or expired");
		}
	}
}