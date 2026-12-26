package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.StaffCategory;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StaffCategoryRepository extends JpaRepository<StaffCategory, Long> {

	Optional<StaffCategory> findByCategoryCode(String categoryCode);
}