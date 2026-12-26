package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.Notification;
import java.util.List;
import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

	List<Notification> findAllByUserIdAndDeletedFalseOrderByCreatedAtDesc(Long userId);
	List<Notification> findAllByUserIdAndDeletedTrueOrderByDeletedAtDesc(Long userId);

	@Query("select n from Notification n where n.user.id = :userId and n.deleted = :deleted "
			+ "and n.createdAt >= :start and n.createdAt < :end order by n.createdAt desc")
	List<Notification> findByUserAndDeletedAndMonth(@Param("userId") Long userId,
			@Param("deleted") boolean deleted, @Param("start") Instant start, @Param("end") Instant end);

	boolean existsByUserIdAndWorkRequestIdAndTitle(Long userId, Long workRequestId, String title);

	long countByUserIdAndDeletedFalseAndReadFalse(Long userId);
}