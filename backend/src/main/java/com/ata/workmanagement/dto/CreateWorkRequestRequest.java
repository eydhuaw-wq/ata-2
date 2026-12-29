package com.ata.workmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import com.ata.workmanagement.common.enums.FileFormat;
import java.math.BigDecimal;
import java.time.Instant;

public record CreateWorkRequestRequest(@NotBlank @Size(max = 200) String title,
		@NotBlank String description, LocalDate deadline,
		@Size(max = 30) String requestCode,
		@Size(max = 150) String department, FileFormat deliveryFormat,
		@Size(max = 1000) String note,
		@Size(max = 100) String st1,
		LocalDate inputDate,
		@Size(max = 100) String projectManagementNumber,
		@Size(max = 150) String businessDivisionName,
		@Size(max = 150) String departmentContactPerson,
		@Size(max = 200) String projectName,
		String workContent,
		FileFormat fileType,
		LocalDate desiredDeliveryDate,
		String remarks,
		BigDecimal jpHours,
		BigDecimal opHours,
		@PositiveOrZero BigDecimal estimatedHours,
		Instant deadlineDatetime,
		@PositiveOrZero Integer quantity) {
}