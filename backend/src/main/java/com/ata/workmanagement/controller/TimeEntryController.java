package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.CreateTimeEntryRequest;
import com.ata.workmanagement.dto.UpdateTimeEntryRequest;
import com.ata.workmanagement.dto.TimeEntryResponse;
import com.ata.workmanagement.dto.StaffHoursSummaryResponse;
import com.ata.workmanagement.service.TimeEntryService;
import jakarta.validation.Valid;
import java.util.List;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class TimeEntryController {

	private final TimeEntryService timeEntryService;

	@PostMapping("/time-entries")
	public ApiResponse<TimeEntryResponse> create(@AuthenticationPrincipal String email,
			@Valid @RequestBody CreateTimeEntryRequest request) {
		return ApiResponse.success("Time entry created successfully", timeEntryService.create(email, request));
	}

	@GetMapping("/work-requests/{requestId}/time-entries")
	public ApiResponse<List<TimeEntryResponse>> listForRequest(@AuthenticationPrincipal String email,
			@PathVariable Long requestId) {
		return ApiResponse.success("Time entries retrieved successfully",
				timeEntryService.listForRequest(email, requestId));
	}

	@GetMapping("/time-entries/summary")
	public ApiResponse<List<StaffHoursSummaryResponse>> summarizeByStaffAndMonth(
			@AuthenticationPrincipal String email,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month) {
		return ApiResponse.success("Monthly staff hours retrieved successfully",
				timeEntryService.summarizeByStaffAndMonth(email, month));
	}

	@PatchMapping("/time-entries/{entryId}")
	public ApiResponse<TimeEntryResponse> update(@AuthenticationPrincipal String email, @PathVariable Long entryId,
			@Valid @RequestBody UpdateTimeEntryRequest request) {
		return ApiResponse.success("Time entry updated successfully", timeEntryService.update(email, entryId, request));
	}
}