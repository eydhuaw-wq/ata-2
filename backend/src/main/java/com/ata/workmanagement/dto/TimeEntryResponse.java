package com.ata.workmanagement.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record TimeEntryResponse(Long id, Long workRequestId, Long userId, LocalDate workDate,
		BigDecimal hours, String description, Instant createdAt, Instant updatedAt) {
}