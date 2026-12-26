package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "work_list_options", uniqueConstraints =
		@UniqueConstraint(name = "uk_work_list_option", columnNames = {"option_type", "code"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkListOption extends AuditableEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "option_type", nullable = false, length = 10)
	private String optionType;

	@Column(nullable = false, length = 30)
	private String code;

	@Column(length = 150)
	private String name;

	@Builder.Default
	@Column(nullable = false)
	private Boolean active = true;
}
