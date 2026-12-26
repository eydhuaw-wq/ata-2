package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.OrganizationType;
import java.time.Instant;

public record OrganizationResponse(Long id, String name, OrganizationType organizationType,
		String departmentContact, String email, String phone, String address, Instant createdAt, Instant updatedAt) {
}