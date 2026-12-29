package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.CustomerMonthlyQuantity;
import com.ata.workmanagement.entity.Organization;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerMonthlyQuantityRepository extends JpaRepository<CustomerMonthlyQuantity, Long> {
	Optional<CustomerMonthlyQuantity> findByOrganizationAndYearAndMonth(Organization organization, Integer year, Integer month);

	@Query("select coalesce(sum(quantity.quantity), 0) from CustomerMonthlyQuantity quantity "
			+ "where quantity.year = :year and quantity.month = :month")
	long sumQuantityByYearAndMonth(@Param("year") Integer year, @Param("month") Integer month);
}
