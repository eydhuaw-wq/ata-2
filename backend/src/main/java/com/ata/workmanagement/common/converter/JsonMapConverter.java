package com.ata.workmanagement.common.converter;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.temporal.TemporalAccessor;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;

@Converter
public class JsonMapConverter implements AttributeConverter<Map<String, Object>, String> {
	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

	@Override
	public String convertToDatabaseColumn(Map<String, Object> attribute) {
		if (attribute == null || attribute.isEmpty()) {
			return "{}";
		}
		try {
			return OBJECT_MAPPER.writeValueAsString(normalize(attribute));
		} catch (Exception exception) {
			throw new IllegalArgumentException("Cannot serialize audit payload", exception);
		}
	}

	private Object normalize(Object value) {
		if (value == null) return null;
		if (value instanceof java.time.LocalDate localDate) return localDate.toString();
		if (value instanceof java.time.Instant instant) return instant.toString();
		if (value instanceof TemporalAccessor temporal) return temporal.toString();
		if (value instanceof BigDecimal decimal) return decimal.toPlainString();
		if (value instanceof Map<?, ?> map) {
			Map<String, Object> normalized = new LinkedHashMap<>();
			map.forEach((key, item) -> normalized.put(String.valueOf(key), normalize(item)));
			return normalized;
		}
		if (value instanceof Iterable<?> iterable) {
			List<Object> normalized = new ArrayList<>();
			iterable.forEach(item -> normalized.add(normalize(item)));
			return normalized;
		}
		return value;
	}

	@Override
	public Map<String, Object> convertToEntityAttribute(String dbData) {
		if (dbData == null || dbData.isBlank()) {
			return new LinkedHashMap<>();
		}
		try {
			return OBJECT_MAPPER.readValue(dbData, new TypeReference<Map<String, Object>>() {});
		} catch (Exception exception) {
			throw new IllegalArgumentException("Cannot deserialize audit payload", exception);
		}
	}
}
