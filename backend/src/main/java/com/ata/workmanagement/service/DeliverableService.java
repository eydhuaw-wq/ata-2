package com.ata.workmanagement.service;

import com.ata.workmanagement.common.enums.EventType;
import com.ata.workmanagement.common.enums.NotificationType;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.dto.RecordDeliverableRequest;
import com.ata.workmanagement.dto.DeliverableResponse;
import com.ata.workmanagement.entity.Deliverable;
import com.ata.workmanagement.repository.DeliverableRepository;
import com.ata.workmanagement.service.NotificationService;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.entity.WorkRequestEvent;
import com.ata.workmanagement.mapper.DeliverableMapper;
import com.ata.workmanagement.repository.WorkRequestEventRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import com.ata.workmanagement.service.WorkRequestService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DeliverableService {

	private final DeliverableRepository deliverableRepository;
	private final UserRepository userRepository;
	private final WorkRequestRepository workRequestRepository;
	private final WorkRequestEventRepository eventRepository;
	private final WorkRequestService workRequestService;
	private final NotificationService notificationService;
	private final DeliverableMapper deliverableMapper;

	@Transactional
	public DeliverableResponse record(String email, Long requestId, RecordDeliverableRequest request) {
		User actor = findUser(email);
		if (!hasRole(actor, "STAFF") && !hasRole(actor, "ADMIN")) {
			throw new BusinessException("Only assigned staff or administrators can record deliverables", HttpStatus.FORBIDDEN);
		}
		workRequestService.get(email, requestId);
		WorkRequest workRequest = workRequestRepository.findById(requestId)
				.orElseThrow(() -> new ResourceNotFoundException("Work request not found"));
		Deliverable deliverable = deliverableRepository.save(Deliverable.builder()
				.workRequest(workRequest).recordedBy(actor).name(request.name().trim())
				.description(request.description()).fileFormat(request.fileFormat()).build());
		eventRepository.save(WorkRequestEvent.builder().workRequest(workRequest).actor(actor)
				.eventType(EventType.DELIVERABLE_RECORDED)
				.payload(Map.of("deliverableId", deliverable.getId(), "fileFormat", deliverable.getFileFormat().name()))
				.build());
		notificationService.create(workRequest.getRequestedBy(), workRequest, NotificationType.DELIVERABLE_RECORDED,
				"Deliverable recorded", "A deliverable was added: " + deliverable.getName());
		return deliverableMapper.toResponse(deliverable);
	}

	@Transactional(readOnly = true)
	public List<DeliverableResponse> list(String email, Long requestId) {
		workRequestService.get(email, requestId);
		return deliverableRepository.findAllByWorkRequestIdOrderByCreatedAtDesc(requestId).stream()
				.map(deliverableMapper::toResponse).toList();
	}

	private User findUser(String email) {
		return userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	private boolean hasRole(User user, String roleName) {
		return user.getRoles().stream().anyMatch(role -> roleName.equals(role.getName()));
	}
}