package com.ata.workmanagement.dto;

import java.math.BigDecimal;

public record MonthlyWorkRequestStatisticsResponse(Integer month, Integer quantity,
		BigDecimal actualTime, BigDecimal standardTime, BigDecimal difference) {
}
