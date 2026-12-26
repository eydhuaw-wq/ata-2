package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record DashboardResponse(long totalWorkRequests, long activeWorkRequests,
		Map<WorkRequestStatus, Long> requestsByStatus, LocalDate capacityMonth, Integer staffCount,
		BigDecimal monthlyCapacityHours, BigDecimal loggedHoursThisMonth,
		BigDecimal remainingCapacityHours) {
}