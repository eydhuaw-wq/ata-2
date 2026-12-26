package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import java.time.Instant;

public record WorkStatusHistoryResponse(Long id, Long changedBy, String changedByName, String changedByRole,
		WorkRequestStatus oldStatus,
		WorkRequestStatus newStatus, String comment, Instant createdAt) {
}