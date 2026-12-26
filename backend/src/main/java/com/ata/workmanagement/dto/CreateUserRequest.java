package com.ata.workmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record CreateUserRequest(@NotBlank @Size(max = 150) String fullName,
		@NotBlank @Email @Size(max = 254) String email,
		@Size(max = 100) String username,
		@NotBlank @Size(min = 12, max = 72) String password,
		Long organizationId, @NotEmpty Set<@NotBlank @Size(max = 40) String> roles,
		Set<@NotBlank @Size(max = 40) String> staffCategoryCodes) {
	public CreateUserRequest(String fullName, String email, String password, Long organizationId,
			Set<@NotBlank @Size(max = 40) String> roles,
			Set<@NotBlank @Size(max = 40) String> staffCategoryCodes) {
		this(fullName, email, null, password, organizationId, roles, staffCategoryCodes);
	}
}