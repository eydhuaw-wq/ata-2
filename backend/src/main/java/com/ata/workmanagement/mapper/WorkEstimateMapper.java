package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.WorkEstimateResponse;
import com.ata.workmanagement.entity.WorkEstimate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WorkEstimateMapper {

	@Mapping(target = "workRequestId", source = "workRequest.id")
	@Mapping(target = "estimatedById", source = "estimatedBy.id")
	WorkEstimateResponse toResponse(WorkEstimate estimate);
}