package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.WorkHourConfirmation;
import com.ata.workmanagement.common.enums.ConfirmationType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkHourConfirmationRepository extends JpaRepository<WorkHourConfirmation, Long> {

	List<WorkHourConfirmation> findAllByWorkRequestIdOrderByCreatedAtDesc(Long workRequestId);

	boolean existsByWorkRequestIdAndConfirmationType(Long workRequestId, ConfirmationType confirmationType);
}