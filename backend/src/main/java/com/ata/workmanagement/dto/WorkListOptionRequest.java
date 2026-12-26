package com.ata.workmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkListOptionRequest(
		@NotBlank @Size(max = 30) String code,
		@Size(max = 150) String name,
		Boolean active) {
}
