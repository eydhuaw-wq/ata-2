package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.AccountStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record UpdateUserRequest(@Size(max = 150) @Pattern(regexp = ".*\\S.*") String fullName,
		AccountStatus accountStatus, @Email @Size(max = 254) String email,
		@Size(max = 100) @Pattern(regexp = ".*\\S.*") String username,
		@Size(min = 12, max = 72) String newPassword,
		Set<@NotBlank @Size(max = 40) String> roles,
		Set<@NotBlank @Size(max = 40) String> staffCategoryCodes, Long organizationId) {
	public UpdateUserRequest(String fullName, AccountStatus accountStatus, String email,
			String newPassword, Set<@NotBlank @Size(max = 40) String> roles,
			Set<@NotBlank @Size(max = 40) String> staffCategoryCodes, Long organizationId) {
		this(fullName, accountStatus, email, null, newPassword, roles, staffCategoryCodes, organizationId);
	}
}