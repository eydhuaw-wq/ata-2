package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.WorkListOption;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkListOptionRepository extends JpaRepository<WorkListOption, Long> {
	List<WorkListOption> findAllByOptionTypeAndActiveTrueOrderByCodeAsc(String optionType);
	List<WorkListOption> findAllByOptionTypeOrderByCodeAsc(String optionType);
	Optional<WorkListOption> findByOptionTypeAndCode(String optionType, String code);
}
