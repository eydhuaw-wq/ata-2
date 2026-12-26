package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import com.ata.workmanagement.common.enums.FileFormat;

public record WorkRequestResponse(Long id, Long organizationId, Long requestedById, String title,
		String description, String requestCode, LocalDate enteredAt, String department,
		FileFormat deliveryFormat, String assigneeName, String jp, String op, String processingContent, String note,
		WorkRequestStatus status, LocalDate deadline, LocalDate originalDeadline, Integer revisionCount,
		BigDecimal estimatedHours, BigDecimal confirmedHours, Instant createdAt, Instant updatedAt,
		String st1, LocalDate inputDate, String projectManagementNumber, String businessDivisionName,
		String departmentContactPerson, String projectName, String workContent, String fileType,
		LocalDate desiredDeliveryDate, String remarks, String progressStatus, LocalDate companyInputDate,
		BigDecimal jpHours, BigDecimal opHours, BigDecimal actualWorkHours, Long createdById,
		Long updatedById, String createdByName, String updatedByName, Instant desiredDeliveryDatetime,
		Integer quantity, String requestedByUsername) {
}