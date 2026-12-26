package com.ata.workmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ata.workmanagement.common.enums.AccountStatus;
import com.ata.workmanagement.entity.MonthlyCapacity;
import com.ata.workmanagement.repository.MonthlyCapacityRepository;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.repository.TimeEntryRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MonthlyCapacityServiceTest {

	@Mock
	private MonthlyCapacityRepository capacityRepository;
	@Mock
	private TimeEntryRepository timeEntryRepository;
	@Mock
	private UserRepository userRepository;

	@Test
	void calculatesCapacityWithoutJoiningTimeEntryRows() {
		User admin = User.builder().id(1L).email("admin@example.com").accountStatus(AccountStatus.ACTIVE)
				.roles(Set.of(Role.builder().name("ADMIN").build())).build();
		LocalDate firstDay = LocalDate.of(2026, 3, 1);
		MonthlyCapacity capacity = MonthlyCapacity.builder().capacityMonth(firstDay).staffCount(4)
				.hoursPerPerson(new BigDecimal("160.00")).build();
		when(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(admin));
		when(capacityRepository.findByCapacityMonth(firstDay)).thenReturn(Optional.of(capacity));
		when(timeEntryRepository.sumHoursForPeriod(firstDay, firstDay.plusMonths(1))).thenReturn(new BigDecimal("80.00"));

		var result = new MonthlyCapacityService(capacityRepository, timeEntryRepository, userRepository)
				.get("admin@example.com", LocalDate.of(2026, 3, 25));

		assertEquals(new BigDecimal("640.00"), result.totalCapacity());
		assertEquals(new BigDecimal("80.00"), result.usedHours());
		assertEquals(new BigDecimal("560.00"), result.remainingHours());
		assertEquals(new BigDecimal("12.50"), result.utilizationPercent());
		verify(timeEntryRepository).sumHoursForPeriod(firstDay, firstDay.plusMonths(1));
	}
}