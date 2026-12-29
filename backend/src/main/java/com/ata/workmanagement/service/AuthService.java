package com.ata.workmanagement.service;

import com.ata.workmanagement.dto.LoginRequest;
import com.ata.workmanagement.dto.LoginResponse;
import com.ata.workmanagement.security.jwt.JwtService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public LoginResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));
		List<String> roles = authentication.getAuthorities().stream()
				.map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
				.toList();
		String token = jwtService.generateToken(authentication.getName(), roles);
		return new LoginResponse(token, "Bearer", jwtService.getExpirationSeconds(), authentication.getName());
	}
}