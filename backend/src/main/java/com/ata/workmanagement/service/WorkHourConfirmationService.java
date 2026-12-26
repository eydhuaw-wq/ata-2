package com.ata.workmanagement.service;

import com.ata.workmanagement.common.enums.ConfirmationType;
import com.ata.workmanagement.common.enums.EventType;
import com.ata.workmanagement.common.enums.NotificationType;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.service.NotificationService;
import com.ata.workmanagement.dto.ConfirmWorkHoursRequest;
import com.ata.workmanagement.dto.WorkHourConfirmationResponse;
import com.ata.workmanagement.entity.WorkHourConfirmation;
import com.ata.workmanagement.repository.WorkHourConfirmationRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.entity.WorkRequestEvent;
import com.ata.workmanagement.repository.WorkRequestEventRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import com.ata.workmanagement.service.WorkRequestService;
import com.ata.workmanagement.mapper.WorkHourConfirmationMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkHourConfirmationService {

	private final WorkHourConfirmationRepository confirmationRepository;
	private final WorkRequestRepository workRequestRepository;
	private final UserRepository userRepository;
	private final WorkRequestEventRepository eventRepository;
	private final NotificationService notificationService;
	private final WorkRequestService workRequestService;
	private final WorkHourConfirmationMapper workHourConfirmationMapper;

	@Transactional
	public WorkHourConfirmationResponse confirm(String email, Long requestId, ConfirmWorkHoursRequest request) {
		User actor = findUser(email);
		requireAdmin(actor);
		WorkRequest workRequest = workRequestRepository.findById(requestId)
				.orElseThrow(() -> new ResourceNotFoundException("Work request not found"));
		if (request.confirmationType() == ConfirmationType.INITIAL
				&& confirmationRepository.existsByWorkRequestIdAndConfirmationType(requestId, ConfirmationType.INITIAL)) {
			throw new BusinessException("Initial hours have already been confirmed", HttpStatus.CONFLICT);
		}
		if (request.confirmationType() == ConfirmationType.ADJUSTMENT
				&& !confirmationRepository.existsByWorkRequestIdAndConfirmationType(requestId, ConfirmationType.INITIAL)) {
			throw new BusinessException("Hours must be initially confirmed before an adjustment");
		}
		workRequest.setConfirmedHours(request.hours());
		workRequestRepository.save(workRequest);
		WorkHourConfirmation confirmation = confirmationRepository.save(WorkHourConfirmation.builder()
				.workRequest(workRequest).confirmedBy(actor).hours(request.hours())
				.confirmationType(request.confirmationType()).note(request.note()).build());
		EventType eventType = request.confirmationType() == ConfirmationType.INITIAL
				? EventType.HOURS_CONFIRMED : EventType.HOURS_ADJUSTED;
		Map<String, Object> payload = new LinkedHashMap<>();
		payload.put("hours", request.hours());
		payload.put("confirmationType", request.confirmationType().name());
		eventRepository.save(WorkRequestEvent.builder().workRequest(workRequest).actor(actor)
				.eventType(eventType).payload(payload).build());
		User customer = workRequest.getRequestedBy();
		NotificationType notificationType = request.confirmationType() == ConfirmationType.INITIAL
				? NotificationType.HOURS_CONFIRMED : NotificationType.HOURS_ADJUSTED;
		notificationService.create(customer, workRequest, notificationType,
				request.confirmationType() == ConfirmationType.INITIAL ? "Work hours confirmed" : "Work hours adjusted",
				"Confirmed hours for request #" + requestId + ": " + request.hours());
		return workHourConfirmationMapper.toResponse(confirmation);
	}

	@Transactional(readOnly = true)
	public List<WorkHourConfirmationResponse> list(String email, Long requestId) {
		workRequestService.get(email, requestId);
		return confirmationRepository.findAllByWorkRequestIdOrderByCreatedAtDesc(requestId).stream()
				.map(workHourConfirmationMapper::toResponse).toList();
	}

	private User findUser(String email) {
		return userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	private void requireAdmin(User user) {
		if (user.getRoles().stream().noneMatch(role -> "ADMIN".equals(role.getName()))) {
			throw new BusinessException("Administrator access is required", HttpStatus.FORBIDDEN);
		}
	}
}