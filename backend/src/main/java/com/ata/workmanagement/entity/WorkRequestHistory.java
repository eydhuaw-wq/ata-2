package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.CreatedEntity;
import com.ata.workmanagement.common.converter.JsonMapConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "work_request_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkRequestHistory extends CreatedEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "work_request_id", nullable = false)
	private WorkRequest workRequest;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "actor_user_id", nullable = false)
	private User actorUser;

	@Column(name = "actor_role", nullable = false, length = 20)
	private String actorRole;

	@Column(name = "action_type", nullable = false, length = 30)
	private String actionType;

	@Column(name = "input_date")
	private LocalDate inputDate;
	@Column(name = "desired_delivery_date")
	private LocalDate desiredDeliveryDate;
	@Column(name = "progress_status", length = 30)
	private String progressStatus;
	@Column(name = "estimated_hours", precision = 8, scale = 2)
	private BigDecimal estimatedHours;
	@Column(name = "actual_work_hours", precision = 8, scale = 2)
	private BigDecimal actualWorkHours;
	@Column(name = "jp_hours", precision = 8, scale = 2)
	private BigDecimal jpHours;
	@Column(name = "op_hours", precision = 8, scale = 2)
	private BigDecimal opHours;
	@Column(name = "assignee_name", length = 150)
	private String assigneeName;

	@Convert(converter = JsonMapConverter.class)
	@Column(name = "changed_fields", columnDefinition = "text")
	private Map<String, Object> changedFields;
}
