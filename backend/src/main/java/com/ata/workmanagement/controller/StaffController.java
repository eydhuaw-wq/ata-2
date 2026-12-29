package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.UserResponse;
import com.ata.workmanagement.service.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/staff")
@PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
@RequiredArgsConstructor
public class StaffController {

	private final UserService userService;

	@GetMapping
	public ApiResponse<List<UserResponse>> list() {
		return ApiResponse.success("Staff members retrieved successfully", userService.listStaff());
	}
}