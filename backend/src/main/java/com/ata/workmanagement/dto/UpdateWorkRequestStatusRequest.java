package com.ata.workmanagement.dto;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateWorkRequestStatusRequest(@NotNull WorkRequestStatus status, @Size(max = 1000) String comment) {
}