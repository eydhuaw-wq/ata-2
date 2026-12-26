package com.ata.workmanagement.service;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.entity.MonthlyCapacity;
import com.ata.workmanagement.repository.MonthlyCapacityRepository;
import com.ata.workmanagement.dto.DashboardResponse;
import com.ata.workmanagement.repository.TimeEntryRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardServiceImpl implements DashboardService {

	private final UserRepository userRepository;
	private final WorkRequestRepository workRequestRepository;
	private final MonthlyCapacityRepository capacityRepository;
	private final TimeEntryRepository timeEntryRepository;

	public DashboardServiceImpl(UserRepository userRepository, WorkRequestRepository workRequestRepository,
			MonthlyCapacityRepository capacityRepository, TimeEntryRepository timeEntryRepository) {
		this.userRepository = userRepository;
		this.workRequestRepository = workRequestRepository;
		this.capacityRepository = capacityRepository;
		this.timeEntryRepository = timeEntryRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public DashboardResponse getSummary(String email) {
		User actor = userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		if (actor.getRoles().stream().noneMatch(role -> "ADMIN".equals(role.getName()))) {
			throw new BusinessException("Administrator access is required", HttpStatus.FORBIDDEN);
		}

		Map<WorkRequestStatus, Long> byStatus = new LinkedHashMap<>();
		long total = 0;
		long active = 0;
		for (WorkRequestStatus status : WorkRequestStatus.values()) {
			long count = workRequestRepository.countByStatus(status);
			byStatus.put(status, count);
			total += count;
			if (status != WorkRequestStatus.COMPLETED && status != WorkRequestStatus.CANCELLED) {
				active += count;
			}
		}

		LocalDate month = LocalDate.now().withDayOfMonth(1);
		MonthlyCapacity capacity = capacityRepository.findByCapacityMonth(month).orElse(null);
		BigDecimal logged = timeEntryRepository.sumHoursForPeriod(month, month.plusMonths(1));
		BigDecimal capacityHours = capacity == null ? BigDecimal.ZERO
				: capacity.getHoursPerPerson().multiply(BigDecimal.valueOf(capacity.getStaffCount()));
		Integer staffCount = capacity == null ? null : capacity.getStaffCount();
		return new DashboardResponse(total, active, Map.copyOf(byStatus), month, staffCount, capacityHours,
				logged, capacityHours.subtract(logged));
	}
}