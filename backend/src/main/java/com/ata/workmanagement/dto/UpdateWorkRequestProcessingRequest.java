package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.enums.FileFormat;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateWorkRequestProcessingRequest(
		@Size(max = 150) String assigneeName,
		@Size(max = 150) String jp,
		@Size(max = 150) String op,
		BigDecimal jpHours,
		BigDecimal opHours,
		@PositiveOrZero BigDecimal estimatedHours,
		@PositiveOrZero BigDecimal confirmedHours,
		@Size(max = 4000) String processingContent,
		LocalDate agreedDeadline,
		LocalDate companyInputDate,
		@NotNull WorkRequestStatus status,
		@Size(max = 1000) String comment) {
}
