package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.OrganizationType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateOrganizationRequest(@NotBlank @Size(max = 150) String name,
		@Size(max = 40) String companyCode,
		@NotNull OrganizationType organizationType, @Size(max = 150) String departmentContact,
		@Email @Size(max = 254) String email, @Size(max = 40) String phone, @Size(max = 500) String address) {
}