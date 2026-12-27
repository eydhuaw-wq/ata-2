package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.CustomerMonthlyQuantity;
import com.ata.workmanagement.entity.Organization;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerMonthlyQuantityRepository extends JpaRepository<CustomerMonthlyQuantity, Long> {
	Optional<CustomerMonthlyQuantity> findByOrganizationAndYearAndMonth(Organization organization, Integer year, Integer month);
}
