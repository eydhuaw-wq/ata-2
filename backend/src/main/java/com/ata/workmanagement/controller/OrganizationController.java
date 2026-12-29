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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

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

	@PatchMapping("/{id}/active")
	public ApiResponse<OrganizationResponse> setActive(@PathVariable Long id,
			@RequestParam boolean active) {
		return ApiResponse.success("Organization status updated", organizationService.setActive(id, active));
	}

	@DeleteMapping("/{id}")
	public ApiResponse<Void> delete(@PathVariable Long id) {
		organizationService.softDelete(id);
		return ApiResponse.success("Organization deleted", null);
	}
}