package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.CreatedEntity;
import com.ata.workmanagement.common.converter.JsonMapConverter;
import com.ata.workmanagement.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.Map;
import jakarta.persistence.Convert;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "work_request_revisions", uniqueConstraints =
		@UniqueConstraint(name = "uk_work_request_revisions_number", columnNames = {"work_request_id", "revision_number"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkRequestRevision extends CreatedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "work_request_id", nullable = false)
	private WorkRequest workRequest;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "revised_by", nullable = false)
	private User revisedBy;

	@Column(name = "revision_number", nullable = false)
	private Integer revisionNumber;

	@Convert(converter = JsonMapConverter.class)
	@Column(name = "changed_fields", nullable = false, columnDefinition = "text")
	private Map<String, Object> changedFields;

	@Column(length = 1000)
	private String comment;
}