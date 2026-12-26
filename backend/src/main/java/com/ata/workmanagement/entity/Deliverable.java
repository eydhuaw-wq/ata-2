package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.CreatedEntity;
import com.ata.workmanagement.common.enums.FileFormat;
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
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "deliverables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deliverable extends CreatedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "work_request_id", nullable = false)
	private WorkRequest workRequest;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "recorded_by", nullable = false)
	private User recordedBy;

	@Column(nullable = false, length = 200)
	private String name;

	@Column(length = 1000)
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "file_format", nullable = false, length = 20)
	private FileFormat fileFormat;
}