package com.ata.workmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.entity.MonthlyCapacity;
import com.ata.workmanagement.repository.MonthlyCapacityRepository;
import com.ata.workmanagement.repository.TimeEntryRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.repository.WorkRequestRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private WorkRequestRepository workRequestRepository;
	@Mock
	private MonthlyCapacityRepository capacityRepository;
	@Mock
	private TimeEntryRepository timeEntryRepository;

	private DashboardService service;

	@BeforeEach
	void setUp() {
		service = new DashboardServiceImpl(userRepository, workRequestRepository, capacityRepository, timeEntryRepository);
	}

	@Test
	void summaryCombinesRequestStatusesAndMonthlyCapacity() {
		User admin = User.builder().email("admin@example.com")
				.roles(Set.of(Role.builder().name("ADMIN").build())).build();
		when(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(admin));
		when(workRequestRepository.countByStatus(any())).thenAnswer(invocation -> {
			WorkRequestStatus status = invocation.getArgument(0);
			return Map.of(WorkRequestStatus.ATA_INPUT, 2L, WorkRequestStatus.ATA_COMPLETED, 1L)
					.getOrDefault(status, 0L);
		});
		when(capacityRepository.findByCapacityMonth(any(LocalDate.class))).thenReturn(Optional.of(MonthlyCapacity.builder()
				.staffCount(5).hoursPerPerson(new BigDecimal("160.00")).build()));
		when(timeEntryRepository.sumHoursForPeriod(any(LocalDate.class), any(LocalDate.class)))
				.thenReturn(new BigDecimal("100.00"));

		var result = service.getSummary("admin@example.com");

		assertEquals(3L, result.totalWorkRequests());
		assertEquals(2L, result.activeWorkRequests());
		assertEquals(2L, result.requestsByStatus().get(WorkRequestStatus.ATA_INPUT));
		assertEquals(new BigDecimal("800.00"), result.monthlyCapacityHours());
		assertEquals(new BigDecimal("100.00"), result.loggedHoursThisMonth());
		assertEquals(new BigDecimal("700.00"), result.remainingCapacityHours());
	}

	@Test
	void nonAdminCannotReadDashboardSummary() {
		User customer = User.builder().email("customer@example.com")
				.roles(Set.of(Role.builder().name("CUSTOMER").build())).build();
		when(userRepository.findByEmailIgnoreCase("customer@example.com")).thenReturn(Optional.of(customer));

		assertThrows(BusinessException.class, () -> service.getSummary("customer@example.com"));
	}
}