package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.WorkRequestEvent;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkRequestEventRepository extends JpaRepository<WorkRequestEvent, Long> {

	List<WorkRequestEvent> findAllByWorkRequestIdOrderByCreatedAtDesc(Long workRequestId);
}