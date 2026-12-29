package com.ata.workmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.isNull;

import com.ata.workmanagement.common.enums.OrganizationType;
import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.service.NotificationService;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.dto.UpdateWorkRequestRequest;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.entity.WorkRequestHistory;
import com.ata.workmanagement.entity.WorkRequestRevision;
import com.ata.workmanagement.mapper.WorkRequestMapperImpl;
import com.ata.workmanagement.repository.WorkRequestEventRepository;
import com.ata.workmanagement.repository.WorkRequestHistoryRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import com.ata.workmanagement.repository.WorkRequestRevisionRepository;
import com.ata.workmanagement.repository.WorkRequestStaffRepository;
import com.ata.workmanagement.repository.WorkStatusHistoryRepository;
import com.ata.workmanagement.repository.CustomerMonthlyQuantityRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class WorkRequestServiceTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private WorkRequestRepository workRequestRepository;
	@Mock
	private WorkRequestRevisionRepository revisionRepository;
	@Mock
	private WorkRequestStaffRepository staffRepository;
	@Mock
	private WorkStatusHistoryRepository statusHistoryRepository;
	@Mock
	private WorkRequestEventRepository eventRepository;
	@Mock
	private WorkRequestHistoryRepository historyRepository;
	@Mock
	private CustomerMonthlyQuantityRepository customerMonthlyQuantityRepository;
	@Mock
	private NotificationService notificationService;

	private WorkRequestService service;
	private User customer;
	private WorkRequest workRequest;

	@BeforeEach
	void setUp() {
		service = new WorkRequestService(userRepository, workRequestRepository, revisionRepository, staffRepository,
				statusHistoryRepository, eventRepository, notificationService, new WorkRequestMapperImpl());
		Organization organization = Organization.builder().id(1L).name("Customer")
				.organizationType(OrganizationType.CUSTOMER).build();
		Role customerRole = Role.builder().id(2L).name("CUSTOMER").build();
		customer = User.builder().id(3L).email("customer@example.com").organization(organization)
				.roles(Set.of(customerRole)).build();
		workRequest = WorkRequest.builder().id(4L).organization(organization).requestedBy(customer)
				.title("Old title").description("Old description").status(WorkRequestStatus.ATA_INPUT)
				.revisionCount(0).confirmedHours(BigDecimal.ZERO).build();
	}

	@Test
	void updateWritesOnlyChangedFieldsAsOneRevision() {
		when(userRepository.findByEmailIgnoreCase("customer@example.com")).thenReturn(Optional.of(customer));
		when(workRequestRepository.findById(4L)).thenReturn(Optional.of(workRequest));
		when(workRequestRepository.save(any(WorkRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

		service.update("customer@example.com", 4L,
				new UpdateWorkRequestRequest("New title", null, null, null, null, null, null, "Updated title"));

		assertEquals(1, workRequest.getRevisionCount());
		assertEquals("New title", workRequest.getTitle());
		ArgumentCaptor<WorkRequestRevision> revisionCaptor = ArgumentCaptor.forClass(WorkRequestRevision.class);
		verify(revisionRepository).save(revisionCaptor.capture());
		Map<?, ?> titleChange = (Map<?, ?>) revisionCaptor.getValue().getChangedFields().get("title");
		assertEquals(Map.of("old", "Old title", "new", "New title"), titleChange);
		assertEquals(1, revisionCaptor.getValue().getChangedFields().size());
	}

	@Test
	void customerCannotReadAnotherOrganizationsRequest() {
		Organization anotherOrganization = Organization.builder().id(99L).name("Other")
				.organizationType(OrganizationType.CUSTOMER).build();
		customer.setOrganization(anotherOrganization);
		when(userRepository.findByEmailIgnoreCase("customer@example.com")).thenReturn(Optional.of(customer));
		when(workRequestRepository.findById(4L)).thenReturn(Optional.of(workRequest));

		assertThrows(ResourceNotFoundException.class, () -> service.get("customer@example.com", 4L));
	}

	@Test
	void monthlyActualHoursSumEachRequestReceivedInTheMonth() {
		WorkRequest inProgress = WorkRequest.builder().id(10L)
				.inputDate(LocalDate.of(2026, 3, 5))
				.quantity(1)
				.actualWorkHours(new BigDecimal("12.5"))
				.status(WorkRequestStatus.DTP_IN_PROGRESS)
				.build();
		WorkRequest completed = WorkRequest.builder().id(11L)
				.inputDate(LocalDate.of(2026, 3, 20))
				.quantity(1)
				.actualWorkHours(new BigDecimal("5.5"))
				.status(WorkRequestStatus.DTP_DELIVERED)
				.build();
		WorkRequest receivedEarlier = WorkRequest.builder().id(12L)
				.inputDate(LocalDate.of(2026, 2, 28))
				.companyInputDate(LocalDate.of(2026, 3, 10))
				.quantity(1)
				.actualWorkHours(new BigDecimal("100"))
				.status(WorkRequestStatus.DTP_DELIVERED)
				.build();
		when(userRepository.findByEmailIgnoreCase("customer@example.com")).thenReturn(Optional.of(customer));
		when(workRequestRepository.searchFiltered(any(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(java.util.List.of(inProgress, completed, receivedEarlier));

		var result = service.statistics("customer@example.com", 2026, 3);

		assertEquals(0, new BigDecimal("18").compareTo(result.actualTime()));
		assertEquals(0, new BigDecimal("302").compareTo(result.difference()));
	}

	@Test
	void staffStatisticsUseAllRequestsAndSumCustomerMonthlyQuantities() {
		User staff = User.builder().id(6L).email("staff@example.com")
				.roles(Set.of(Role.builder().name("STAFF").build())).build();
		Organization firstOrganization = Organization.builder().id(10L).name("Customer A")
				.organizationType(OrganizationType.CUSTOMER).build();
		Organization secondOrganization = Organization.builder().id(11L).name("Customer B")
				.organizationType(OrganizationType.CUSTOMER).build();
		WorkRequest firstRequest = WorkRequest.builder().id(20L).organization(firstOrganization)
				.inputDate(LocalDate.of(2026, 3, 5)).actualWorkHours(new BigDecimal("8")).build();
		WorkRequest secondRequest = WorkRequest.builder().id(21L).organization(secondOrganization)
				.inputDate(LocalDate.of(2026, 3, 10)).actualWorkHours(new BigDecimal("12")).build();
		WorkRequestService statisticsService = new WorkRequestService(
				userRepository, workRequestRepository, revisionRepository, staffRepository,
				statusHistoryRepository, eventRepository, null, notificationService,
				new WorkRequestMapperImpl(), customerMonthlyQuantityRepository);
		when(userRepository.findByEmailIgnoreCase("staff@example.com")).thenReturn(Optional.of(staff));
		when(workRequestRepository.searchFiltered(any(), any(), any(), any(), any(), any(), any(), any()))
				.thenReturn(java.util.List.of(firstRequest, secondRequest));
		when(customerMonthlyQuantityRepository.sumQuantityByYearAndMonth(anyInt(), anyInt()))
				.thenAnswer(invocation -> invocation.<Integer>getArgument(1) == 3 ? 3L : 0L);

		var result = statisticsService.statistics("staff@example.com", 2026, 3);

		assertEquals(3, result.quantity());
		assertEquals(0, new BigDecimal("20").compareTo(result.actualTime()));
		assertEquals(0, new BigDecimal("480").compareTo(result.standardTime()));
		assertEquals(0, new BigDecimal("460").compareTo(result.difference()));
		verify(workRequestRepository).searchFiltered(
				isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull());
	}

	@Test
	void adminCanUpdateOnlyTheDesiredDeliveryDate() {
		User admin = User.builder().id(5L).email("admin@example.com")
				.roles(Set.of(Role.builder().name("ADMIN").build())).build();
		LocalDate newDate = LocalDate.of(2026, 4, 10);
		Instant newDateTime = Instant.parse("2026-04-10T02:00:00Z");
		when(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(admin));
		when(workRequestRepository.findById(4L)).thenReturn(Optional.of(workRequest));
		when(workRequestRepository.save(any(WorkRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

		service.update("admin@example.com", 4L, new UpdateWorkRequestRequest(
				null, null, null, null, null, null, null, "Deadline update",
				null, null, null, null, null, null, null, null,
				newDate, null, newDateTime, null));

		assertEquals(newDate, workRequest.getDesiredDeliveryDate());
		assertEquals(newDateTime, workRequest.getDesiredDeliveryDatetime());
		assertEquals("Old title", workRequest.getTitle());
	}

	@Test
	void staffCanUpdateOnlyTheDesiredDeliveryDate() {
		User staff = User.builder().id(6L).email("staff@example.com")
				.roles(Set.of(Role.builder().name("STAFF").build())).build();
		LocalDate newDate = LocalDate.of(2026, 4, 10);
		Instant newDateTime = Instant.parse("2026-04-10T02:00:00Z");
		WorkRequestService serviceWithHistory = new WorkRequestService(
				userRepository, workRequestRepository, revisionRepository, staffRepository,
				statusHistoryRepository, eventRepository, historyRepository, notificationService,
				new WorkRequestMapperImpl(), null);
		when(userRepository.findByEmailIgnoreCase("staff@example.com")).thenReturn(Optional.of(staff));
		when(workRequestRepository.findById(4L)).thenReturn(Optional.of(workRequest));
		when(workRequestRepository.save(any(WorkRequest.class))).thenAnswer(invocation -> invocation.getArgument(0));

		serviceWithHistory.update("staff@example.com", 4L, new UpdateWorkRequestRequest(
				null, null, null, null, null, null, null, "Staff deadline update",
				null, null, null, null, null, null, null, null,
				newDate, null, newDateTime, null));

		assertEquals(newDate, workRequest.getDesiredDeliveryDate());
		assertEquals(newDateTime, workRequest.getDesiredDeliveryDatetime());
		assertEquals("Old title", workRequest.getTitle());
		verify(historyRepository, never()).save(any(WorkRequestHistory.class));
		verifyNoInteractions(eventRepository);
	}

	@Test
	void staffCannotUpdateCustomerFieldsThroughGeneralUpdate() {
		User staff = User.builder().id(6L).email("staff@example.com")
				.roles(Set.of(Role.builder().name("STAFF").build())).build();
		when(userRepository.findByEmailIgnoreCase("staff@example.com")).thenReturn(Optional.of(staff));

		assertThrows(BusinessException.class, () -> service.update("staff@example.com", 4L,
				new UpdateWorkRequestRequest(
						"Changed title", null, null, null, null, null, null, null,
						null, null, null, null, null, null, null, null,
						LocalDate.of(2026, 4, 10), null, Instant.parse("2026-04-10T02:00:00Z"), null)));
		assertEquals("Old title", workRequest.getTitle());
	}

	@Test
	void adminCannotUpdateCustomerFieldsThroughGeneralUpdate() {
		User admin = User.builder().id(5L).email("admin@example.com")
				.roles(Set.of(Role.builder().name("ADMIN").build())).build();
		when(userRepository.findByEmailIgnoreCase("admin@example.com")).thenReturn(Optional.of(admin));

		assertThrows(BusinessException.class, () -> service.update("admin@example.com", 4L,
				new UpdateWorkRequestRequest(
						"Changed title", null, null, null, null, null, null, null,
						null, null, null, null, null, null, null, null,
						LocalDate.of(2026, 4, 10), null, Instant.parse("2026-04-10T02:00:00Z"), null)));
		assertEquals("Old title", workRequest.getTitle());
	}
}