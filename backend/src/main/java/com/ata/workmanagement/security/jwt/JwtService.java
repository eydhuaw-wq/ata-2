package com.ata.workmanagement.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

	private final SecretKey signingKey;
	private final Duration expiration;

	public JwtService(@Value("${app.security.jwt.secret}") String secret,
			@Value("${app.security.jwt.expiration}") Duration expiration) {
		if (secret.isBlank()) {
			throw new IllegalStateException("JWT_SECRET must be configured with a Base64-encoded key of at least 256 bits");
		}
		try {
			this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
		} catch (RuntimeException exception) {
			throw new IllegalStateException("JWT_SECRET must be a valid Base64-encoded key of at least 256 bits", exception);
		}
		if (expiration.isZero() || expiration.isNegative()) {
			throw new IllegalArgumentException("JWT expiration must be a positive duration");
		}
		this.expiration = expiration;
	}

	public String generateToken(String subject, List<String> roles) {
		Instant issuedAt = Instant.now();
		return Jwts.builder()
				.subject(subject)
				.claim("roles", roles)
				.issuedAt(Date.from(issuedAt))
				.expiration(Date.from(issuedAt.plus(expiration)))
				.signWith(signingKey)
				.compact();
	}

	public long getExpirationSeconds() {
		return expiration.toSeconds();
	}

	public Claims parseClaims(String token) {
		return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
	}
}