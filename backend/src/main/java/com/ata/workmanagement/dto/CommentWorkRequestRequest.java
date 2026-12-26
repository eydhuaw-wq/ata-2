package com.ata.workmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentWorkRequestRequest(
		@NotBlank @Size(max = 1000) String comment) {
}