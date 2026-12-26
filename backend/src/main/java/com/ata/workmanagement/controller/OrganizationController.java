package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.CreateOrganizationRequest;
import com.ata.workmanagement.dto.OrganizationResponse;
import com.ata.workmanagement.service.OrganizationService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/organizations")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class OrganizationController {

	private final OrganizationService organizationService;

	@PostMapping
	public ApiResponse<OrganizationResponse> create(@Valid @RequestBody CreateOrganizationRequest request) {
		return ApiResponse.success("Organization created successfully", organizationService.create(request));
	}

	@GetMapping
	public ApiResponse<List<OrganizationResponse>> list() {
		return ApiResponse.success("Organizations retrieved successfully", organizationService.list());
	}
}