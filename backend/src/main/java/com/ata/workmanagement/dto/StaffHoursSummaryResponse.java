package com.ata.workmanagement.dto;

import java.math.BigDecimal;

public record StaffHoursSummaryResponse(Long staffId, String staffName, BigDecimal hours) {
}