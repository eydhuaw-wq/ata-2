package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.DeliverableResponse;
import com.ata.workmanagement.entity.Deliverable;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DeliverableMapper {

	@Mapping(target = "workRequestId", source = "workRequest.id")
	@Mapping(target = "recordedById", source = "recordedBy.id")
	DeliverableResponse toResponse(Deliverable deliverable);
}