package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.LoginRequest;
import com.ata.workmanagement.dto.LoginResponse;
import com.ata.workmanagement.dto.ChangePasswordRequest;
import com.ata.workmanagement.service.AuthService;
import com.ata.workmanagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

	private final AuthService authService;
	private final UserService userService;

	@PostMapping("/login")
	public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
		return ApiResponse.success("Authenticated successfully", authService.login(request));
	}

	@PostMapping("/change-password")
	public ApiResponse<Void> changePassword(@AuthenticationPrincipal String email,
			@Valid @RequestBody ChangePasswordRequest request) {
		userService.changePassword(email, request);
		return ApiResponse.success("Password changed successfully", null);
	}
}