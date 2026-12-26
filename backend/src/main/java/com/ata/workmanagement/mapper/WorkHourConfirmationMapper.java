package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.WorkHourConfirmationResponse;
import com.ata.workmanagement.entity.WorkHourConfirmation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WorkHourConfirmationMapper {

	@Mapping(target = "workRequestId", source = "workRequest.id")
	@Mapping(target = "confirmedById", source = "confirmedBy.id")
	WorkHourConfirmationResponse toResponse(WorkHourConfirmation confirmation);
}