package com.ata.workmanagement.entity;

import com.ata.workmanagement.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "monthly_capacities", uniqueConstraints =
		@UniqueConstraint(name = "uk_monthly_capacities_month", columnNames = "capacity_month"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyCapacity extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "capacity_month", nullable = false)
	private LocalDate capacityMonth;

	@Column(name = "staff_count", nullable = false)
	private Integer staffCount;

	@Column(name = "hours_per_person", nullable = false, precision = 8, scale = 2)
	@Builder.Default
	private BigDecimal hoursPerPerson = new BigDecimal("160.00");
}