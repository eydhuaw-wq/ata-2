package com.ata.workmanagement.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

public record WorkRequestHistoryResponse(Long id, Long workRequestId, Long actorUserId, String actorName,
		String actorRole, String actionType, LocalDate inputDate, LocalDate desiredDeliveryDate,
		String progressStatus, BigDecimal estimatedHours, BigDecimal actualWorkHours,
		BigDecimal jpHours, BigDecimal opHours, String assigneeName, Map<String, Object> changedFields,
		Instant createdAt) {
}
