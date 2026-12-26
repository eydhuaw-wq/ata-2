package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.NotificationType;
import java.time.Instant;

public record NotificationResponse(Long id, Long workRequestId, NotificationType notificationType,
		String workRequestCode, String workRequestTitle, String title, String message,
		String senderRole, boolean read, boolean deleted, Instant createdAt, Instant readAt, Instant deletedAt) {
}