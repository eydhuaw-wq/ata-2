package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.NotificationResponse;
import com.ata.workmanagement.service.NotificationService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

	private final NotificationService notificationService;

	@GetMapping
	public ApiResponse<List<NotificationResponse>> list(@AuthenticationPrincipal String email) {
		return ApiResponse.success("Notifications retrieved successfully", notificationService.list(email));
	}

	@GetMapping("/trash")
	public ApiResponse<List<NotificationResponse>> listTrash(@AuthenticationPrincipal String email,
			@RequestParam(required = false) Integer month,
			@RequestParam(required = false) Integer year) {
		return ApiResponse.success("Trash notifications retrieved successfully",
				notificationService.listFiltered(email, month, year, true));
	}

	@GetMapping("/filtered")
	public ApiResponse<List<NotificationResponse>> listFiltered(@AuthenticationPrincipal String email,
			@RequestParam(required = false) Integer month,
			@RequestParam(required = false) Integer year) {
		return ApiResponse.success("Notifications retrieved successfully",
				notificationService.listFiltered(email, month, year, false));
	}

	@GetMapping("/unread-count")
	public ApiResponse<Long> countUnread(@AuthenticationPrincipal String email) {
		return ApiResponse.success("Unread notification count retrieved successfully",
				notificationService.countUnread(email));
	}

	@PatchMapping("/{notificationId}/read")
	public ApiResponse<NotificationResponse> markRead(@AuthenticationPrincipal String email,
			@PathVariable Long notificationId) {
		return ApiResponse.success("Notification marked as read", notificationService.markRead(email, notificationId));
	}

	@PatchMapping("/{notificationId}/unread")
	public ApiResponse<NotificationResponse> markUnread(@AuthenticationPrincipal String email,
			@PathVariable Long notificationId) {
		return ApiResponse.success("Notification marked as unread", notificationService.markUnread(email, notificationId));
	}

	@PatchMapping("/{notificationId}/trash")
	public ApiResponse<NotificationResponse> moveToTrash(@AuthenticationPrincipal String email,
			@PathVariable Long notificationId) {
		return ApiResponse.success("Notification moved to trash", notificationService.softDelete(email, notificationId));
	}

	@PatchMapping("/{notificationId}/restore")
	public ApiResponse<NotificationResponse> restore(@AuthenticationPrincipal String email,
			@PathVariable Long notificationId) {
		return ApiResponse.success("Notification restored", notificationService.restore(email, notificationId));
	}

	@DeleteMapping("/{notificationId}/permanent")
	public ApiResponse<Void> permanentDelete(@AuthenticationPrincipal String email,
			@PathVariable Long notificationId) {
		notificationService.permanentDelete(email, notificationId);
		return ApiResponse.success("Notification permanently deleted", null);
	}
}