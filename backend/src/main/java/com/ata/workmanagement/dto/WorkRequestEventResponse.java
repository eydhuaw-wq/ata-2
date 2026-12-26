package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.EventType;
import java.time.Instant;
import java.util.Map;

public record WorkRequestEventResponse(Long id, Long actorId, String actorName, String actorRole, EventType eventType,
		Map<String, Object> payload, Instant createdAt) {
}