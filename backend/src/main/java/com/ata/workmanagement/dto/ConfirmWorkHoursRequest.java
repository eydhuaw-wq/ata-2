package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.ConfirmationType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ConfirmWorkHoursRequest(@NotNull @PositiveOrZero BigDecimal hours,
		@NotNull ConfirmationType confirmationType, @Size(max = 1000) String note) {
}