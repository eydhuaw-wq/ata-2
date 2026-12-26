package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.FileFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RecordDeliverableRequest(@NotBlank @Size(max = 200) String name,
		@Size(max = 1000) String description, @NotNull FileFormat fileFormat) {
}