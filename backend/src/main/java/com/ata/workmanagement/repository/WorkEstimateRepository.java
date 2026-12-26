package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.WorkEstimate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkEstimateRepository extends JpaRepository<WorkEstimate, Long> {

	List<WorkEstimate> findAllByWorkRequestIdOrderByCreatedAtDesc(Long workRequestId);

	boolean existsByWorkRequestIdAndNotes(Long workRequestId, String notes);
}