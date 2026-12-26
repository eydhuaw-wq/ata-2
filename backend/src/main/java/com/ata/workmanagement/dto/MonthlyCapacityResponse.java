package com.ata.workmanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MonthlyCapacityResponse(LocalDate capacityMonth, Integer staffCount, BigDecimal hoursPerPerson,
		BigDecimal totalCapacity, BigDecimal usedHours, BigDecimal remainingHours, BigDecimal utilizationPercent) {
}