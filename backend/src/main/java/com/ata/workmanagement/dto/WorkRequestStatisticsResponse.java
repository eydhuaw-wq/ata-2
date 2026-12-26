package com.ata.workmanagement.dto;

import java.math.BigDecimal;
import java.util.List;

public record WorkRequestStatisticsResponse(Integer year, Integer month, boolean allYear,
		Integer quantity, BigDecimal actualTime, BigDecimal standardTime, BigDecimal difference,
		List<MonthlyWorkRequestStatisticsResponse> months) {
}
