package com.ata.workmanagement.dto;

import java.time.Instant;
import java.util.Map;

public record WorkRequestRevisionResponse(Long id, Long revisedBy, Integer revisionNumber,
		Map<String, Object> changedFields, String comment, Instant createdAt) {
}