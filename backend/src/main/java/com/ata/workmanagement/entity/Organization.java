package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.AuditableEntity;
import com.ata.workmanagement.common.enums.OrganizationType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "organizations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Organization extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 150)
	private String name;

	@Column(name = "company_code", unique = true, length = 40)
	private String companyCode;

	@Builder.Default
	@Column(nullable = false)
	private boolean active = true;

	@Column(name = "deleted_at")
	private java.time.Instant deletedAt;

	@Enumerated(EnumType.STRING)
	@Column(name = "organization_type", nullable = false, length = 20)
	private OrganizationType organizationType;

	@Column(name = "department_contact", length = 150)
	private String departmentContact;

	@Column(length = 254)
	private String email;

	@Column(length = 40)
	private String phone;

	@Column(length = 500)
	private String address;
}