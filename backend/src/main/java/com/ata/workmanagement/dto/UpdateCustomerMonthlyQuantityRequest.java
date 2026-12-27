package com.ata.workmanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateCustomerMonthlyQuantityRequest(
		@NotNull Integer year,
		@NotNull @Min(1) @Max(12) Integer month,
		@NotNull @Min(0) Integer quantity) {
}
