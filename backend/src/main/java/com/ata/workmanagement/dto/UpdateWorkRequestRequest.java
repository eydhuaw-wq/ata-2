package com.ata.workmanagement.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.Instant;
import jakarta.validation.constraints.PositiveOrZero;
import com.ata.workmanagement.common.enums.FileFormat;
import java.math.BigDecimal;

public record UpdateWorkRequestRequest(@Size(max = 200) @Pattern(regexp = "(?s).*\\S.*") String title,
		@Pattern(regexp = "(?s).*\\S.*") String description, LocalDate deadline,
		@Size(max = 30) String requestCode,
		@Size(max = 150) String department,
		FileFormat deliveryFormat,
		@Size(max = 1000) String note,
		@Size(max = 1000) String comment,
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
		Instant deadlineDatetime,
		@PositiveOrZero Integer quantity) {
	public UpdateWorkRequestRequest(String title, String description, LocalDate deadline,
			String requestCode, String department, FileFormat deliveryFormat,
			String note, String comment) {
		this(title, description, deadline, requestCode, department, deliveryFormat, note, comment,
				null, null, null, null, null, null, null, null, null, null, null, null);
	}
}