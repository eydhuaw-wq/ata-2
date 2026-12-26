package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.WorkRequestRevision;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkRequestRevisionRepository extends JpaRepository<WorkRequestRevision, Long> {

	List<WorkRequestRevision> findAllByWorkRequestIdOrderByRevisionNumberDesc(Long workRequestId);
}