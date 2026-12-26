package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.Deliverable;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {

	List<Deliverable> findAllByWorkRequestIdOrderByCreatedAtDesc(Long workRequestId);

	boolean existsByWorkRequestIdAndName(Long workRequestId, String name);
}