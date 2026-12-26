package com.ata.workmanagement.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateTimeEntryRequest(@Positive BigDecimal hours, LocalDate workDate,
		@Size(max = 1000) String description) {
}