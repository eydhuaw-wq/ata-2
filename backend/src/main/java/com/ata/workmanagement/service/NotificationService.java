package com.ata.workmanagement.service;

import com.ata.workmanagement.common.enums.NotificationType;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.dto.NotificationResponse;
import com.ata.workmanagement.entity.Notification;
import com.ata.workmanagement.repository.NotificationRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.mapper.NotificationMapper;
import java.time.Instant;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@Service
@RequiredArgsConstructor
public class NotificationService {

	private final NotificationRepository notificationRepository;
	private final UserRepository userRepository;
	private final SimpMessagingTemplate messagingTemplate;
	private final NotificationMapper notificationMapper;

	@Transactional(readOnly = true)
	public List<NotificationResponse> list(String email) {
		User user = findUser(email);
		return notificationRepository.findAllByUserIdAndDeletedFalseOrderByCreatedAtDesc(user.getId()).stream()
				.map(notificationMapper::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public List<NotificationResponse> listFiltered(String email, Integer month, Integer year, boolean trash) {
		User user = findUser(email);
		List<Notification> notifications;
		if (month != null && year != null) {
			ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");
			ZonedDateTime start = ZonedDateTime.of(year, month, 1, 0, 0, 0, 0, zone);
			ZonedDateTime end = start.plusMonths(1);
			notifications = notificationRepository.findByUserAndDeletedAndMonth(
					user.getId(), trash, start.toInstant(), end.toInstant());
		} else {
			notifications = trash
					? notificationRepository.findAllByUserIdAndDeletedTrueOrderByDeletedAtDesc(user.getId())
					: notificationRepository.findAllByUserIdAndDeletedFalseOrderByCreatedAtDesc(user.getId());
		}
		return notifications.stream().map(notificationMapper::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public long countUnread(String email) {
		return notificationRepository.countByUserIdAndDeletedFalseAndReadFalse(findUser(email).getId());
	}

	@Transactional
	public NotificationResponse markRead(String email, Long notificationId) {
		User user = findUser(email);
		Notification notification = notificationRepository.findById(notificationId)
				.orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
		if (!notification.getUser().getId().equals(user.getId())) {
			throw new ResourceNotFoundException("Notification not found");
		}
		if (!notification.getRead()) {
			notification.setRead(true);
			notification.setReadAt(Instant.now());
		}
		return notificationMapper.toResponse(notificationRepository.save(notification));
	}

	@Transactional
	public NotificationResponse markUnread(String email, Long notificationId) {
		Notification notification = findOwnedNotification(email, notificationId);
		if (notification.getDeleted()) {
			throw new ResourceNotFoundException("Notification not found");
		}
		notification.setRead(false);
		notification.setReadAt(null);
		return notificationMapper.toResponse(notificationRepository.save(notification));
	}

	@Transactional
	public NotificationResponse softDelete(String email, Long notificationId) {
		Notification notification = findOwnedNotification(email, notificationId);
		notification.setDeleted(true);
		notification.setDeletedAt(Instant.now());
		return notificationMapper.toResponse(notificationRepository.save(notification));
	}

	@Transactional
	public NotificationResponse restore(String email, Long notificationId) {
		Notification notification = findOwnedNotification(email, notificationId);
		if (!notification.getDeleted()) {
			return notificationMapper.toResponse(notification);
		}
		notification.setDeleted(false);
		notification.setDeletedAt(null);
		return notificationMapper.toResponse(notificationRepository.save(notification));
	}

	@Transactional
	public void permanentDelete(String email, Long notificationId) {
		Notification notification = findOwnedNotification(email, notificationId);
		if (!notification.getDeleted()) {
			throw new ResourceNotFoundException("Notification must be in trash before permanent deletion");
		}
		notificationRepository.delete(notification);
	}

	private Notification findOwnedNotification(String email, Long notificationId) {
		User user = findUser(email);
		Notification notification = notificationRepository.findById(notificationId)
				.orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
		if (!notification.getUser().getId().equals(user.getId())) {
			throw new ResourceNotFoundException("Notification not found");
		}
		return notification;
	}

	@Transactional
	public Notification create(User recipient, WorkRequest workRequest, NotificationType type, String title,
			String message) {
		Notification notification = notificationRepository.save(Notification.builder().user(recipient).workRequest(workRequest)
				.notificationType(type).title(title).message(message).read(false).build());
		NotificationResponse response = notificationMapper.toResponse(notification);
		String email = recipient.getEmail();
		Runnable send = () -> messagingTemplate.convertAndSendToUser(email, "/queue/notifications", response);
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
				@Override
				public void afterCommit() {
					send.run();
				}
			});
		} else {
			send.run();
		}
		return notification;
	}

	private User findUser(String email) {
		return userRepository.findByEmailIgnoreCase(email)
				.or(() -> userRepository.findByUsernameIgnoreCase(email))
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}
}