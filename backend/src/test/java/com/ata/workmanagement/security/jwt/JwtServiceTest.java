package com.ata.workmanagement.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

	private static final String TEST_SECRET = "QUFBQUFBQUFBQUFBQUFBQUFBQUFBQUFBQUFBQUFBQUE=";

	@Test
	void generatedTokenContainsSubjectAndRoles() {
		JwtService jwtService = new JwtService(TEST_SECRET, Duration.ofMinutes(15));

		var claims = jwtService.parseClaims(jwtService.generateToken("user@example.com", List.of("CUSTOMER")));

		assertThat(claims.getSubject()).isEqualTo("user@example.com");
		assertThat(claims.get("roles", Object.class)).isEqualTo(List.of("CUSTOMER"));
	}
}