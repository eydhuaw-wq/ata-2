package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.AccountStatus;
import java.time.Instant;
import java.util.Set;

public record UserResponse(Long id, Long organizationId, String fullName, String email, String username,
		AccountStatus accountStatus, Set<String> roles, Set<String> staffCategoryCodes,
		Instant createdAt, Instant updatedAt) {
}