package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.RecordDeliverableRequest;
import com.ata.workmanagement.dto.DeliverableResponse;
import com.ata.workmanagement.service.DeliverableService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/work-requests/{requestId}/deliverables")
@RequiredArgsConstructor
public class DeliverableController {

	private final DeliverableService deliverableService;

	@PostMapping
	public ApiResponse<DeliverableResponse> record(@AuthenticationPrincipal String email,
			@PathVariable Long requestId, @Valid @RequestBody RecordDeliverableRequest request) {
		return ApiResponse.success("Deliverable recorded successfully",
				deliverableService.record(email, requestId, request));
	}

	@GetMapping
	public ApiResponse<List<DeliverableResponse>> list(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Deliverables retrieved successfully", deliverableService.list(email, requestId));
	}
}