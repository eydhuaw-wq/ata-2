package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.CreateUserRequest;
import com.ata.workmanagement.dto.UpdateUserRequest;
import com.ata.workmanagement.dto.UserResponse;
import com.ata.workmanagement.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@GetMapping
	public ApiResponse<List<UserResponse>> list() {
		return ApiResponse.success("Users retrieved successfully", userService.list());
	}

	@GetMapping("/{userId}")
	public ApiResponse<UserResponse> getById(@PathVariable Long userId) {
		return ApiResponse.success("User retrieved successfully", userService.getById(userId));
	}

	@PostMapping
	public ApiResponse<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
		return ApiResponse.success("User created successfully", userService.create(request));
	}

	@PatchMapping("/{userId}")
	public ApiResponse<UserResponse> update(@PathVariable Long userId,
			@Valid @RequestBody UpdateUserRequest request) {
		return ApiResponse.success("User updated successfully", userService.update(userId, request));
	}

	@DeleteMapping("/{userId}")
	public ApiResponse<Void> delete(@PathVariable Long userId) {
		userService.softDelete(userId);
		return ApiResponse.success("User deleted", null);
	}
}