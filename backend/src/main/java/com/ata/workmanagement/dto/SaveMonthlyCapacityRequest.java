package com.ata.workmanagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record SaveMonthlyCapacityRequest(@NotNull LocalDate capacityMonth,
		@NotNull @PositiveOrZero Integer staffCount, @DecimalMin("0.01") BigDecimal hoursPerPerson) {
}