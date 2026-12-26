package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.CreatedEntity;
import com.ata.workmanagement.common.enums.NotificationType;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.entity.WorkRequest;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification extends CreatedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "work_request_id")
	private WorkRequest workRequest;

	@Enumerated(EnumType.STRING)
	@Column(name = "notification_type", nullable = false, length = 40)
	private NotificationType notificationType;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(nullable = false, length = 1000)
	private String message;

	@Column(name = "is_read", nullable = false)
	@Builder.Default
	private Boolean read = false;

	@Column(name = "read_at")
	private Instant readAt;

	@Builder.Default
	@Column(name = "is_deleted", nullable = false)
	private Boolean deleted = false;

	@Column(name = "deleted_at")
	private Instant deletedAt;
}