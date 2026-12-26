package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.WorkRequestHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkRequestHistoryRepository extends JpaRepository<WorkRequestHistory, Long> {
	List<WorkRequestHistory> findAllByWorkRequestIdOrderByCreatedAtDesc(Long workRequestId);
}
