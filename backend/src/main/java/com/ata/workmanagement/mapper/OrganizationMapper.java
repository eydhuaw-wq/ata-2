package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.OrganizationResponse;
import com.ata.workmanagement.entity.Organization;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface OrganizationMapper {

	OrganizationResponse toResponse(Organization organization);
}