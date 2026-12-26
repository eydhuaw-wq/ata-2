package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.MonthlyCapacity;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MonthlyCapacityRepository extends JpaRepository<MonthlyCapacity, Long> {

	Optional<MonthlyCapacity> findByCapacityMonth(LocalDate capacityMonth);
}