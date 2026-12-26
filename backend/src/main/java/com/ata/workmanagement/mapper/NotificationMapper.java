package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.NotificationResponse;
import com.ata.workmanagement.entity.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface NotificationMapper {

	@Mapping(target = "workRequestId", source = "workRequest.id")
	@Mapping(target = "workRequestCode", source = "workRequest.requestCode")
	@Mapping(target = "workRequestTitle", source = "workRequest.title")
	@Mapping(target = "senderRole", expression = "java(senderRole(notification))")
	@Mapping(target = "deleted", source = "deleted")
	NotificationResponse toResponse(Notification notification);

	default String senderRole(com.ata.workmanagement.entity.Notification notification) {
		return switch (notification.getNotificationType()) {
			case NEW_REQUEST, NEW_REVISION, COMMENTED -> "CUSTOMER";
			default -> "COMPANY";
		};
	}
}