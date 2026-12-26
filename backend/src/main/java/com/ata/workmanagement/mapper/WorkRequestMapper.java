package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.WorkRequestEventResponse;
import com.ata.workmanagement.dto.WorkRequestHistoryResponse;
import com.ata.workmanagement.dto.WorkRequestRevisionResponse;
import com.ata.workmanagement.dto.WorkRequestResponse;
import com.ata.workmanagement.dto.WorkStatusHistoryResponse;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.entity.WorkRequestEvent;
import com.ata.workmanagement.entity.WorkRequestRevision;
import com.ata.workmanagement.entity.WorkRequestHistory;
import com.ata.workmanagement.entity.WorkStatusHistory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface WorkRequestMapper {

	@Mapping(target = "organizationId", source = "organization.id")
	@Mapping(target = "requestedById", source = "requestedBy.id")
	@Mapping(target = "createdById", source = "createdBy.id")
	@Mapping(target = "updatedById", source = "updatedBy.id")
	@Mapping(target = "createdByName", expression = "java(workRequest.getCreatedBy() == null ? null : workRequest.getCreatedBy().getFullName())")
	@Mapping(target = "updatedByName", expression = "java(workRequest.getUpdatedBy() == null ? null : workRequest.getUpdatedBy().getFullName())")
	@Mapping(target = "requestedByUsername", expression = "java(workRequest.getRequestedBy() == null ? null : workRequest.getRequestedBy().getUsername())")
	WorkRequestResponse toResponse(WorkRequest workRequest);

	@Mapping(target = "revisedBy", source = "revisedBy.id")
	WorkRequestRevisionResponse toResponse(WorkRequestRevision revision);

	@Mapping(target = "changedBy", source = "changedBy.id")
	@Mapping(target = "changedByName", expression = "java(history.getChangedBy() == null ? null : history.getChangedBy().getFullName())")
	@Mapping(target = "changedByRole", expression = "java(primaryRole(history.getChangedBy()))")
	WorkStatusHistoryResponse toResponse(WorkStatusHistory history);

	@Mapping(target = "actorId", source = "actor.id")
	@Mapping(target = "actorName", expression = "java(event.getActor() == null ? null : event.getActor().getFullName())")
	@Mapping(target = "actorRole", expression = "java(primaryRole(event.getActor()))")
	WorkRequestEventResponse toResponse(WorkRequestEvent event);

	@Mapping(target = "workRequestId", source = "workRequest.id")
	@Mapping(target = "actorUserId", source = "actorUser.id")
	@Mapping(target = "actorName", expression = "java(history.getActorUser() == null ? null : history.getActorUser().getFullName())")
	WorkRequestHistoryResponse toResponse(WorkRequestHistory history);

	default String primaryRole(com.ata.workmanagement.entity.User user) {
		if (user == null || user.getRoles() == null) return null;
		boolean customer = user.getRoles().stream()
				.map(com.ata.workmanagement.entity.Role::getName).anyMatch("CUSTOMER"::equals);
		if (customer) return "CUSTOMER";
		boolean company = user.getRoles().stream()
				.map(com.ata.workmanagement.entity.Role::getName)
				.anyMatch(role -> "COMPANY".equals(role) || "STAFF".equals(role) || "ADMIN".equals(role));
		return company ? "COMPANY" : null;
	}
}