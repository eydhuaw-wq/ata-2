package com.ata.workmanagement.repository;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.entity.WorkStatusHistory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkStatusHistoryRepository extends JpaRepository<WorkStatusHistory, Long> {

	List<WorkStatusHistory> findAllByWorkRequestIdOrderByCreatedAtDesc(Long workRequestId);

	boolean existsByWorkRequestIdAndNewStatusAndComment(Long workRequestId,
			WorkRequestStatus newStatus, String comment);
}