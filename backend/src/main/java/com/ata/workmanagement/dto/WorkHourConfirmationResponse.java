package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.ConfirmationType;
import java.math.BigDecimal;
import java.time.Instant;

public record WorkHourConfirmationResponse(Long id, Long workRequestId, Long confirmedById,
		BigDecimal hours, ConfirmationType confirmationType, String note, Instant createdAt) {
}