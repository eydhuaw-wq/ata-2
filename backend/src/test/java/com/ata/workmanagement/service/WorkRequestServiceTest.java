package com.ata.workmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ata.workmanagement.common.enums.OrganizationType;
import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.service.NotificationService;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.dto.UpdateWorkRequestRequest;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.entity.WorkRequestRevision;
import com.ata.workmanagement.mapper.WorkRequestMapperImpl;
import com.ata.workmanagement.repository.WorkRequestEventRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import com.ata.workmanagement.repository.WorkRequestRevisionRepository;
import com.ata.workmanagement.repository.WorkRequestStaffRepository;
import com.ata.workmanagement.repository.WorkStatusHistoryRepository;
import java.math.BigDecimal;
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
				.title("Old title").description("Old description").status(WorkRequestStatus.SUBMITTED)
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
}