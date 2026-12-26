package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "staff_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffCategory extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "category_code", nullable = false, unique = true, length = 40)
	private String categoryCode;

	@Column(nullable = false, length = 100)
	private String name;
}