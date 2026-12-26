package com.ata.workmanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateTimeEntryRequest(@NotNull Long workRequestId, @NotNull LocalDate workDate,
		@NotNull @Positive BigDecimal hours, @Size(max = 1000) String description) {
}