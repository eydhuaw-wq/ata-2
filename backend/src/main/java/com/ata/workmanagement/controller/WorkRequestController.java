package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.CommentWorkRequestRequest;
import com.ata.workmanagement.dto.CreateWorkRequestRequest;
import com.ata.workmanagement.dto.UpdateWorkRequestRequest;
import com.ata.workmanagement.dto.UpdateWorkRequestStatusRequest;
import com.ata.workmanagement.dto.UpdateWorkRequestProcessingRequest;
import com.ata.workmanagement.dto.WorkRequestEventResponse;
import com.ata.workmanagement.dto.WorkRequestRevisionResponse;
import com.ata.workmanagement.dto.WorkRequestResponse;
import com.ata.workmanagement.dto.WorkStatusHistoryResponse;
import com.ata.workmanagement.dto.WorkRequestStatisticsResponse;
import com.ata.workmanagement.dto.WorkRequestHistoryResponse;
import com.ata.workmanagement.dto.UpdateCustomerMonthlyQuantityRequest;
import com.ata.workmanagement.service.WorkRequestService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
@RequestMapping("/api/v1/work-requests")
@RequiredArgsConstructor
public class WorkRequestController {

	private final WorkRequestService workRequestService;

	@GetMapping("/statistics")
	public ApiResponse<WorkRequestStatisticsResponse> statistics(@AuthenticationPrincipal String email,
			@RequestParam Integer year,
			@RequestParam(required = false) Integer month) {
		return ApiResponse.success("Work request statistics retrieved successfully",
				workRequestService.statistics(email, year, month));
	}

	@PatchMapping("/statistics/quantity")
	@PreAuthorize("hasRole('CUSTOMER')")
	public ApiResponse<Integer> updateMonthlyQuantity(@AuthenticationPrincipal String email,
			@Valid @RequestBody UpdateCustomerMonthlyQuantityRequest request) {
		return ApiResponse.success("Monthly quantity updated successfully",
				workRequestService.updateMonthlyQuantity(email, request));
	}

	@PostMapping
	public ApiResponse<WorkRequestResponse> create(@AuthenticationPrincipal String email,
			@Valid @RequestBody CreateWorkRequestRequest request) {
		return ApiResponse.success("Work request created successfully", workRequestService.create(email, request));
	}

	@GetMapping
	public ApiResponse<List<WorkRequestResponse>> list(@AuthenticationPrincipal String email,
			@RequestParam(required = false) WorkRequestStatus status,
			@RequestParam(required = false) String search,
			@RequestParam(required = false) Integer month,
			@RequestParam(required = false) Integer year,
			@RequestParam(required = false) Long assigneeId,
			@RequestParam(required = false) String projectName) {
		return ApiResponse.success("Work requests retrieved successfully",
				workRequestService.list(email, status, search, month, year, assigneeId, projectName));
	}

	@GetMapping("/paged")
	public ApiResponse<Page<WorkRequestResponse>> listPaged(@AuthenticationPrincipal String email,
			@RequestParam(required = false) WorkRequestStatus status,
			@RequestParam(required = false) String search,
			@RequestParam(required = false) Integer month,
			@RequestParam(required = false) Integer year,
			@RequestParam(required = false) Long assigneeId,
			@RequestParam(required = false) String projectName,
			Pageable pageable) {
		return ApiResponse.success("Work requests retrieved successfully",
				workRequestService.listPaged(email, status, search, month, year, assigneeId, projectName, pageable));
	}

	@GetMapping("/{requestId}")
	public ApiResponse<WorkRequestResponse> get(@AuthenticationPrincipal String email, @PathVariable Long requestId) {
		return ApiResponse.success("Work request retrieved successfully", workRequestService.get(email, requestId));
	}

	@GetMapping("/{requestId}/revisions")
	public ApiResponse<List<WorkRequestRevisionResponse>> listRevisions(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Work request revisions retrieved successfully",
				workRequestService.listRevisions(email, requestId));
	}

	@GetMapping("/{requestId}/status-history")
	public ApiResponse<List<WorkStatusHistoryResponse>> listStatusHistory(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Work request status history retrieved successfully",
				workRequestService.listStatusHistory(email, requestId));
	}

	@GetMapping("/{requestId}/events")
	public ApiResponse<List<WorkRequestEventResponse>> listEvents(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Work request events retrieved successfully",
				workRequestService.listEvents(email, requestId));
	}

	@GetMapping("/{requestId}/history")
	public ApiResponse<List<WorkRequestHistoryResponse>> listHistory(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Work request history retrieved successfully",
				workRequestService.listHistory(email, requestId));
	}

	@PostMapping("/{requestId}/comments")
	public ApiResponse<Void> comment(@AuthenticationPrincipal String email, @PathVariable Long requestId,
			@Valid @RequestBody CommentWorkRequestRequest request) {
		workRequestService.comment(email, requestId, request);
		return ApiResponse.success("Comment recorded successfully", null);
	}

	@PatchMapping("/{requestId}")
	public ApiResponse<WorkRequestResponse> update(@AuthenticationPrincipal String email, @PathVariable Long requestId,
			@Valid @RequestBody UpdateWorkRequestRequest request) {
		return ApiResponse.success("Work request updated successfully",
				workRequestService.update(email, requestId, request));
	}

	@PatchMapping("/{requestId}/status")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN') or hasRole('STAFF') or hasRole('CUSTOMER')")
	public ApiResponse<WorkRequestResponse> updateStatus(@AuthenticationPrincipal String email,
			@PathVariable Long requestId, @Valid @RequestBody UpdateWorkRequestStatusRequest request) {
		return ApiResponse.success("Work request status updated successfully",
				workRequestService.updateStatus(email, requestId, request));
	}

	@PatchMapping("/{requestId}/processing")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN') or hasRole('STAFF')")
	public ApiResponse<WorkRequestResponse> updateProcessing(@AuthenticationPrincipal String email,
			@PathVariable Long requestId, @Valid @RequestBody UpdateWorkRequestProcessingRequest request) {
		return ApiResponse.success("Work request processing updated successfully",
				workRequestService.updateProcessing(email, requestId, request));
	}

	@PostMapping("/{requestId}/staff/{staffId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ApiResponse<Void> assignStaff(@AuthenticationPrincipal String email, @PathVariable Long requestId,
			@PathVariable Long staffId) {
		workRequestService.assignStaff(email, requestId, staffId);
		return ApiResponse.success("Staff assigned successfully", null);
	}

	@DeleteMapping("/{requestId}/staff/{staffId}")
	@PreAuthorize("hasRole('ADMIN')")
	public ApiResponse<Void> removeStaff(@AuthenticationPrincipal String email, @PathVariable Long requestId,
			@PathVariable Long staffId) {
		workRequestService.removeStaff(email, requestId, staffId);
		return ApiResponse.success("Staff assignment removed successfully", null);
	}
}