package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.FileFormat;
import java.time.Instant;

public record DeliverableResponse(Long id, Long workRequestId, Long recordedById, String name,
		String description, FileFormat fileFormat, Instant createdAt) {
}