package com.ata.workmanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateWorkEstimateRequest(@NotNull @Positive BigDecimal estimatedHours,
		@Size(max = 1000) String notes) {
}