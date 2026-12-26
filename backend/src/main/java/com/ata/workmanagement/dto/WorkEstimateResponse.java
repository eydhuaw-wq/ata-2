package com.ata.workmanagement.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record WorkEstimateResponse(Long id, Long workRequestId, Long estimatedById,
		BigDecimal estimatedHours, String notes, Instant createdAt) {
}