package com.ata.workmanagement.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.cors.CorsConfigurationSource;

@SpringJUnitConfig(CorsConfig.class)
@TestPropertySource(locations = "classpath:application.properties")
class CorsConfigTest {

	@Autowired
	private CorsConfigurationSource corsConfigurationSource;

	@Test
	void allowsBothLocalhostFrontendOriginsForCorsRequests() {
		MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/v1/auth/login");

		var configuration = corsConfigurationSource.getCorsConfiguration(request);

		assertThat(configuration).isNotNull();
		assertThat(configuration.checkOrigin("http://localhost:3000")).isEqualTo("http://localhost:3000");
		assertThat(configuration.checkOrigin("http://127.0.0.1:3000")).isEqualTo("http://127.0.0.1:3000");
	}
}