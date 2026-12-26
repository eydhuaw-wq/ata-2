package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.TimeEntryResponse;
import com.ata.workmanagement.entity.TimeEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TimeEntryMapper {

	@Mapping(target = "workRequestId", source = "workRequest.id")
	@Mapping(target = "userId", source = "user.id")
	TimeEntryResponse toResponse(TimeEntry entry);
}