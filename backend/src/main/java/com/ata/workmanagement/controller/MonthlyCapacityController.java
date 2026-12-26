package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.SaveMonthlyCapacityRequest;
import com.ata.workmanagement.dto.MonthlyCapacityResponse;
import com.ata.workmanagement.service.MonthlyCapacityService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/monthly-capacities")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class MonthlyCapacityController {

	private final MonthlyCapacityService capacityService;

	@GetMapping("/{month}")
	public ApiResponse<MonthlyCapacityResponse> get(@AuthenticationPrincipal String email,
			@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month) {
		return ApiResponse.success("Monthly capacity retrieved successfully", capacityService.get(email, month));
	}

	@PutMapping
	public ApiResponse<MonthlyCapacityResponse> save(@AuthenticationPrincipal String email,
			@Valid @RequestBody SaveMonthlyCapacityRequest request) {
		return ApiResponse.success("Monthly capacity saved successfully", capacityService.save(email, request));
	}
}
