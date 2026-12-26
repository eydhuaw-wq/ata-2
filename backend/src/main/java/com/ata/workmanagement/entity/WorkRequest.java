package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.AuditableEntity;
import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.enums.FileFormat;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.entity.User;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "work_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkRequest extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "organization_id", nullable = false)
	private Organization organization;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "requested_by", nullable = false)
	private User requestedBy;

	@Column(name = "st1", length = 100)
	private String st1;

	@Column(name = "input_date")
	private LocalDate inputDate;

	@Column(name = "project_management_number", length = 100)
	private String projectManagementNumber;

	@Column(name = "business_division_name", length = 150)
	private String businessDivisionName;

	@Column(name = "department_contact_person", length = 150)
	private String departmentContactPerson;

	@Column(name = "project_name", length = 200)
	private String projectName;

	@Column(name = "work_content", columnDefinition = "text")
	private String workContent;

	@Column(name = "file_type", length = 20)
	private String fileType;

	@Column(name = "desired_delivery_date")
	private LocalDate desiredDeliveryDate;

	@Column(name = "desired_delivery_datetime")
	private java.time.Instant desiredDeliveryDatetime;

	@Column(columnDefinition = "text")
	private String remarks;

	@Column(name = "progress_status", length = 30)
	private String progressStatus;

	@Column(name = "company_input_date")
	private LocalDate companyInputDate;

	@Column(name = "jp_hours", precision = 8, scale = 2)
	private BigDecimal jpHours;

	@Column(name = "op_hours", precision = 8, scale = 2)
	private BigDecimal opHours;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(nullable = false, columnDefinition = "text")
	private String description;

	@Column(name = "request_code", length = 30, unique = true)
	private String requestCode;

	@Column(name = "entered_at")
	private LocalDate enteredAt;

	@Column(length = 150)
	private String department;

	@Column(name = "delivery_format", length = 20)
	@Enumerated(EnumType.STRING)
	private FileFormat deliveryFormat;

	@Column(name = "assignee_name", length = 150)
	private String assigneeName;

	@Column(length = 150)
	private String jp;

	@Column(length = 150)
	private String op;

	@Column(name = "processing_content", columnDefinition = "text")
	private String processingContent;

	@Column(length = 1000)
	private String note;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	@Builder.Default
	private WorkRequestStatus status = WorkRequestStatus.SUBMITTED;

	private LocalDate deadline;

	@Column(name = "original_deadline")
	private LocalDate originalDeadline;

	@Column(name = "revision_count", nullable = false)
	@Builder.Default
	private Integer revisionCount = 0;

	@Column(nullable = false)
	@Builder.Default
	private Integer quantity = 0;

	@Column(name = "estimated_hours", precision = 8, scale = 2)
	private BigDecimal estimatedHours;

	@Column(name = "confirmed_hours", nullable = false, precision = 8, scale = 2)
	@Builder.Default
	private BigDecimal confirmedHours = BigDecimal.ZERO;

	@Column(name = "actual_work_hours", nullable = false, precision = 8, scale = 2)
	@Builder.Default
	private BigDecimal actualWorkHours = BigDecimal.ZERO;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "created_by")
	private User createdBy;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "updated_by")
	private User updatedBy;
}