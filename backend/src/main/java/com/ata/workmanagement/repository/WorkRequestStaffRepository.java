package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.WorkRequestStaff;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkRequestStaffRepository extends JpaRepository<WorkRequestStaff, Long> {

	List<WorkRequestStaff> findAllByWorkRequestId(Long workRequestId);

	Optional<WorkRequestStaff> findByWorkRequestIdAndStaffId(Long workRequestId, Long staffId);

	boolean existsByWorkRequestIdAndStaffId(Long workRequestId, Long staffId);
}