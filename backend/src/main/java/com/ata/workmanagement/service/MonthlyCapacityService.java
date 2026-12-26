package com.ata.workmanagement.service;

import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.dto.SaveMonthlyCapacityRequest;
import com.ata.workmanagement.dto.MonthlyCapacityResponse;
import com.ata.workmanagement.entity.MonthlyCapacity;
import com.ata.workmanagement.repository.MonthlyCapacityRepository;
import com.ata.workmanagement.repository.TimeEntryRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MonthlyCapacityService {

	private static final BigDecimal DEFAULT_HOURS_PER_PERSON = new BigDecimal("160.00");

	private final MonthlyCapacityRepository capacityRepository;
	private final TimeEntryRepository timeEntryRepository;
	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public MonthlyCapacityResponse get(String email, LocalDate month) {
		requireAdmin(email);
		LocalDate firstDay = month.withDayOfMonth(1);
		MonthlyCapacity capacity = capacityRepository.findByCapacityMonth(firstDay)
				.orElseThrow(() -> new ResourceNotFoundException("Monthly capacity not configured"));
		return summarize(capacity);
	}

	@Transactional
	public MonthlyCapacityResponse save(String email, SaveMonthlyCapacityRequest request) {
		requireAdmin(email);
		if (request.capacityMonth().getDayOfMonth() != 1) {
			throw new BusinessException("Capacity month must be the first day of a month");
		}
		MonthlyCapacity capacity = capacityRepository.findByCapacityMonth(request.capacityMonth())
				.orElseGet(() -> MonthlyCapacity.builder()
						.capacityMonth(request.capacityMonth()).hoursPerPerson(DEFAULT_HOURS_PER_PERSON).build());
		capacity.setStaffCount(request.staffCount());
		capacity.setHoursPerPerson(request.hoursPerPerson() == null
				? DEFAULT_HOURS_PER_PERSON : request.hoursPerPerson());
		return summarize(capacityRepository.save(capacity));
	}

	private MonthlyCapacityResponse summarize(MonthlyCapacity capacity) {
		LocalDate from = capacity.getCapacityMonth();
		LocalDate to = from.plusMonths(1);
		BigDecimal total = capacity.getHoursPerPerson().multiply(BigDecimal.valueOf(capacity.getStaffCount()));
		BigDecimal used = timeEntryRepository.sumHoursForPeriod(from, to);
		BigDecimal remaining = total.subtract(used);
		BigDecimal utilization = total.signum() == 0 ? BigDecimal.ZERO
				: used.multiply(BigDecimal.valueOf(100)).divide(total, 2, RoundingMode.HALF_UP);
		return new MonthlyCapacityResponse(from, capacity.getStaffCount(), capacity.getHoursPerPerson(), total,
				used, remaining, utilization);
	}

	private void requireAdmin(String email) {
		User user = userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		boolean admin = user.getRoles().stream().anyMatch(role -> "ADMIN".equals(role.getName()));
		if (!admin) {
			throw new BusinessException("Administrator access is required", HttpStatus.FORBIDDEN);
		}
	}
}