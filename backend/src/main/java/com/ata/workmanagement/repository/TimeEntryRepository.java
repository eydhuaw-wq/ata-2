package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.TimeEntry;
import com.ata.workmanagement.dto.StaffHoursSummaryResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TimeEntryRepository extends JpaRepository<TimeEntry, Long> {

	List<TimeEntry> findAllByWorkRequestIdOrderByWorkDateDesc(Long workRequestId);

	boolean existsByWorkRequestIdAndUserIdAndWorkDateAndDescription(Long workRequestId, Long userId,
			LocalDate workDate, String description);

	@Query("select coalesce(sum(entry.hours), 0) from TimeEntry entry "
			+ "where entry.workDate >= :from and entry.workDate < :to")
	BigDecimal sumHoursForPeriod(@Param("from") LocalDate from, @Param("to") LocalDate to);

	@Query("select coalesce(sum(entry.hours), 0) from TimeEntry entry "
			+ "where entry.user.id = :userId and entry.workDate >= :from and entry.workDate < :to")
	BigDecimal sumHoursForUserAndPeriod(@Param("userId") Long userId, @Param("from") LocalDate from,
			@Param("to") LocalDate to);

	@Query("select new com.ata.workmanagement.dto.StaffHoursSummaryResponse("
			+ "entry.user.id, entry.user.fullName, sum(entry.hours)) from TimeEntry entry "
			+ "where entry.workDate >= :from and entry.workDate < :to "
			+ "and (:userId is null or entry.user.id = :userId) "
			+ "group by entry.user.id, entry.user.fullName order by entry.user.fullName")
	List<StaffHoursSummaryResponse> summarizeHoursByStaff(@Param("userId") Long userId,
			@Param("from") LocalDate from, @Param("to") LocalDate to);
}