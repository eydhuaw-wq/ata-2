package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.ConfirmWorkHoursRequest;
import com.ata.workmanagement.dto.WorkHourConfirmationResponse;
import com.ata.workmanagement.service.WorkHourConfirmationService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/work-requests/{requestId}/hours-confirmations")
@RequiredArgsConstructor
public class WorkHourConfirmationController {

	private final WorkHourConfirmationService confirmationService;

	@PostMapping
	@PreAuthorize("hasRole('ADMIN')")
	public ApiResponse<WorkHourConfirmationResponse> confirm(@AuthenticationPrincipal String email,
			@PathVariable Long requestId, @Valid @RequestBody ConfirmWorkHoursRequest request) {
		return ApiResponse.success("Work hours confirmed successfully",
				confirmationService.confirm(email, requestId, request));
	}

	@GetMapping
	public ApiResponse<List<WorkHourConfirmationResponse>> list(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Work hour confirmations retrieved successfully",
				confirmationService.list(email, requestId));
	}
}