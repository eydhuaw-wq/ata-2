package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.CreateWorkEstimateRequest;
import com.ata.workmanagement.dto.WorkEstimateResponse;
import com.ata.workmanagement.service.WorkEstimateService;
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
@RequestMapping("/api/v1/work-requests/{requestId}/estimates")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class WorkEstimateController {

	private final WorkEstimateService estimateService;

	@PostMapping
	public ApiResponse<WorkEstimateResponse> create(@AuthenticationPrincipal String email,
			@PathVariable Long requestId, @Valid @RequestBody CreateWorkEstimateRequest request) {
		return ApiResponse.success("Work estimate recorded successfully",
				estimateService.create(email, requestId, request));
	}

	@GetMapping
	public ApiResponse<List<WorkEstimateResponse>> list(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Work estimates retrieved successfully", estimateService.list(email, requestId));
	}
}