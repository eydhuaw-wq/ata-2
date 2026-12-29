package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.OrganizationType;
import java.time.Instant;

public record OrganizationResponse(Long id, String name, OrganizationType organizationType,
		String departmentContact, String email, String phone, String address, String companyCode,
		boolean active, Instant deletedAt, Instant createdAt, Instant updatedAt) {
}