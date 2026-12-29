package com.ata.workmanagement.service;

import com.ata.workmanagement.common.enums.EventType;
import com.ata.workmanagement.common.enums.NotificationType;
import com.ata.workmanagement.common.enums.OrganizationType;
import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.service.NotificationService;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.dto.CreateWorkRequestRequest;
import com.ata.workmanagement.dto.CommentWorkRequestRequest;
import com.ata.workmanagement.dto.UpdateWorkRequestRequest;
import com.ata.workmanagement.dto.UpdateWorkRequestStatusRequest;
import com.ata.workmanagement.dto.UpdateWorkRequestProcessingRequest;
import com.ata.workmanagement.dto.WorkRequestEventResponse;
import com.ata.workmanagement.dto.WorkRequestRevisionResponse;
import com.ata.workmanagement.dto.WorkRequestResponse;
import com.ata.workmanagement.dto.WorkStatusHistoryResponse;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.entity.WorkRequestEvent;
import com.ata.workmanagement.entity.WorkRequestRevision;
import com.ata.workmanagement.entity.WorkRequestStaff;
import com.ata.workmanagement.entity.WorkStatusHistory;
import com.ata.workmanagement.mapper.WorkRequestMapper;
import com.ata.workmanagement.repository.WorkRequestEventRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import com.ata.workmanagement.repository.WorkRequestRevisionRepository;
import com.ata.workmanagement.repository.WorkRequestStaffRepository;
import com.ata.workmanagement.repository.WorkStatusHistoryRepository;
import com.ata.workmanagement.repository.WorkRequestHistoryRepository;
import com.ata.workmanagement.repository.CustomerMonthlyQuantityRepository;
import com.ata.workmanagement.entity.CustomerMonthlyQuantity;
import com.ata.workmanagement.dto.UpdateCustomerMonthlyQuantityRequest;
import com.ata.workmanagement.dto.WorkRequestHistoryResponse;
import com.ata.workmanagement.dto.WorkRequestStatisticsResponse;
import com.ata.workmanagement.dto.MonthlyWorkRequestStatisticsResponse;
import com.ata.workmanagement.entity.WorkRequestHistory;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class WorkRequestService {
	private static final ZoneId JAPAN_ZONE = ZoneId.of("Asia/Tokyo");
	private static LocalDate japanToday() {
		return LocalDate.now(JAPAN_ZONE);
	}

	private final UserRepository userRepository;
	private final WorkRequestRepository workRequestRepository;
	private final WorkRequestRevisionRepository revisionRepository;
	private final WorkRequestStaffRepository staffRepository;
	private final WorkStatusHistoryRepository statusHistoryRepository;
	private final WorkRequestEventRepository eventRepository;
	private final WorkRequestHistoryRepository historyRepository;
	private final CustomerMonthlyQuantityRepository customerMonthlyQuantityRepository;
	private final NotificationService notificationService;
	private final WorkRequestMapper mapper;

	public WorkRequestService(UserRepository userRepository, WorkRequestRepository workRequestRepository,
			WorkRequestRevisionRepository revisionRepository, WorkRequestStaffRepository staffRepository,
			WorkStatusHistoryRepository statusHistoryRepository, WorkRequestEventRepository eventRepository,
			NotificationService notificationService, WorkRequestMapper mapper) {
		this.userRepository = userRepository;
		this.workRequestRepository = workRequestRepository;
		this.revisionRepository = revisionRepository;
		this.staffRepository = staffRepository;
		this.statusHistoryRepository = statusHistoryRepository;
		this.eventRepository = eventRepository;
		this.historyRepository = null;
		this.customerMonthlyQuantityRepository = null;
		this.notificationService = notificationService;
		this.mapper = mapper;
	}

	@Autowired
	public WorkRequestService(UserRepository userRepository, WorkRequestRepository workRequestRepository,
			WorkRequestRevisionRepository revisionRepository, WorkRequestStaffRepository staffRepository,
			WorkStatusHistoryRepository statusHistoryRepository, WorkRequestEventRepository eventRepository,
			WorkRequestHistoryRepository historyRepository, NotificationService notificationService,
			WorkRequestMapper mapper, CustomerMonthlyQuantityRepository customerMonthlyQuantityRepository) {
		this.userRepository = userRepository;
		this.workRequestRepository = workRequestRepository;
		this.revisionRepository = revisionRepository;
		this.staffRepository = staffRepository;
		this.statusHistoryRepository = statusHistoryRepository;
		this.eventRepository = eventRepository;
		this.historyRepository = historyRepository;
		this.customerMonthlyQuantityRepository = customerMonthlyQuantityRepository;
		this.notificationService = notificationService;
		this.mapper = mapper;
	}

	@Transactional
	public WorkRequestResponse create(String email, CreateWorkRequestRequest request) {
		User actor = findUser(email);
		requireRole(actor, "CUSTOMER");
		Organization organization = actor.getOrganization();
		if (organization == null || organization.getOrganizationType() != OrganizationType.CUSTOMER) {
			throw new BusinessException("A customer organization is required to create a work request",
					HttpStatus.FORBIDDEN);
		}
		String requestCode = request.requestCode() == null ? null : request.requestCode().trim();
		if (requestCode == null || requestCode.isEmpty()) {
			throw new BusinessException("依頼番号を入力してください");
		}
		if (workRequestRepository.findByRequestCode(requestCode).isPresent()) {
			throw new BusinessException("依頼番号は既に登録されています", HttpStatus.CONFLICT);
		}
		WorkRequest workRequest = WorkRequest.builder()
				.organization(organization)
				.requestedBy(actor)
				.title(request.title().trim())
				.description(request.description().trim())
				.deadline(request.deadline())
				.originalDeadline(request.deadline())
				.desiredDeliveryDatetime(request.deadlineDatetime())
				.projectName(request.projectName() == null ? request.title().trim() : request.projectName().trim())
				.workContent(request.workContent() == null ? request.description().trim() : request.workContent().trim())
				.requestCode(requestCode == null || requestCode.isBlank() ? null : requestCode)
				.projectManagementNumber(request.projectManagementNumber() == null ? requestCode : request.projectManagementNumber().trim())
				.enteredAt(japanToday())
				.inputDate(japanToday())
				.department(request.department() == null ? null : request.department().trim())
				.businessDivisionName(request.businessDivisionName() == null
						? (request.department() == null ? null : request.department().trim())
						: request.businessDivisionName().trim())
				.departmentContactPerson(actor.getUsername())
				.deliveryFormat(request.deliveryFormat())
				.fileType(request.fileType() == null
						? (request.deliveryFormat() == null ? null : request.deliveryFormat().name())
						: request.fileType().name())
				.note(request.note() == null ? null : request.note().trim())
				.remarks(request.remarks() == null
						? (request.note() == null ? null : request.note().trim())
						: request.remarks().trim())
				.desiredDeliveryDate(request.desiredDeliveryDate() == null ? request.deadline() : request.desiredDeliveryDate())
				.progressStatus(WorkRequestStatus.ATA_INPUT.name())
				.jpHours(request.jpHours())
				.opHours(request.opHours())
				.estimatedHours(request.estimatedHours() == null
						? java.math.BigDecimal.ZERO : request.estimatedHours())
				.quantity(request.quantity() == null ? 0 : Math.max(request.quantity(), 0))
				.status(WorkRequestStatus.ATA_INPUT)
				.revisionCount(0)
				.createdBy(actor)
				.updatedBy(actor)
				.build();
		workRequest = workRequestRepository.save(workRequest);
		Map<String, Object> initialChanges = new LinkedHashMap<>();
		initialChanges.put("progressStatus", changeValue(null, WorkRequestStatus.ATA_INPUT.name()));
		initialChanges.put("estimatedHours", changeValue(null, workRequest.getEstimatedHours()));
		initialChanges.put("actualWorkHours", changeValue(null, workRequest.getActualWorkHours()));
		saveHistory(workRequest, actor, "CUSTOMER", "CREATE", initialChanges);
		statusHistoryRepository.save(WorkStatusHistory.builder()
				.workRequest(workRequest).changedBy(actor).newStatus(WorkRequestStatus.ATA_INPUT).build());
		Map<String, Object> createdPayload = new LinkedHashMap<>();
		createdPayload.put("representativeName",
				workRequest.getDepartment() == null || workRequest.getDepartment().isBlank()
						? actor.getFullName() : workRequest.getDepartment());
		createdPayload.put("department", workRequest.getDepartment());
		createdPayload.put("requestCode", workRequest.getRequestCode());
		recordEvent(workRequest, actor, EventType.CREATED, createdPayload);
		Set<Long> companyRecipientIds = new java.util.HashSet<>();
		for (User company : userRepository.findAllByRoles_Name("ADMIN")) {
			if (companyRecipientIds.add(company.getId())) notificationService.create(company, workRequest,
					NotificationType.NEW_REQUEST, "新しい作業依頼", workRequest.getTitle());
		}
		for (User company : userRepository.findAllByRoles_Name("STAFF")) {
			if (companyRecipientIds.add(company.getId())) notificationService.create(company, workRequest,
					NotificationType.NEW_REQUEST, "新しい作業依頼", workRequest.getTitle());
		}
		return mapper.toResponse(workRequest);
	}

	@Transactional(readOnly = true)
	public List<WorkRequestResponse> list(String email, WorkRequestStatus status, String title,
			Integer month, Integer year, Long assigneeId, String projectName) {
		User actor = findUser(email);
		Long organizationId = null;
		Long staffId = null;
		if (!hasRole(actor, "ADMIN")) {
			if (hasRole(actor, "CUSTOMER")) {
				organizationId = customerOrganizationId(actor);
			} else if (hasRole(actor, "STAFF")) {
				staffId = null;
			} else {
				throw new BusinessException("User is not authorized to view work requests", HttpStatus.FORBIDDEN);
			}
		}
		String normalizedTitle = title == null || title.isBlank() ? null : title.trim();
		LocalDate startDate = month != null && year != null
				? LocalDate.of(year, month, 1) : null;
		LocalDate endDate = startDate == null ? null : startDate.plusMonths(1);
		List<WorkRequest> requests = workRequestRepository.searchFiltered(
				organizationId, staffId, status, normalizedTitle, startDate, endDate, assigneeId,
				projectName == null || projectName.isBlank() ? null : projectName.trim());
		return requests.stream().map(request -> toResponseForActor(actor, request)).toList();
	}

	@Transactional(readOnly = true)
	public WorkRequestResponse get(String email, Long requestId) {
		User actor = findUser(email);
		return toResponseForActor(actor, findAccessibleRequest(actor, requestId));
	}

	@Transactional(readOnly = true)
	public WorkRequestStatisticsResponse statistics(String email, Integer year, Integer month) {
		User actor = findUser(email);
		Long organizationId = null;
		Long staffId = null;
		if (!hasRole(actor, "ADMIN")) {
			if (hasRole(actor, "CUSTOMER")) organizationId = customerOrganizationId(actor);
			else if (hasRole(actor, "STAFF")) staffId = actor.getId();
		}
		List<WorkRequest> requests = workRequestRepository.searchFiltered(
				organizationId, staffId, null, null, null, null, null, null);
		if (hasRole(actor, "ADMIN")) {
			Organization customerOrganization = requests.stream()
					.map(WorkRequest::getOrganization)
					.filter(Objects::nonNull)
					.filter(organization -> organization.getOrganizationType() == OrganizationType.CUSTOMER)
					.findFirst()
					.orElse(null);
			if (customerOrganization != null) {
				organizationId = customerOrganization.getId();
				final Long customerOrganizationId = organizationId;
				requests = requests.stream()
						.filter(request -> request.getOrganization() != null
								&& Objects.equals(request.getOrganization().getId(), customerOrganizationId))
						.toList();
			}
		}
		java.util.function.Function<WorkRequest, LocalDate> quantityDate = request ->
				request.getInputDate() != null ? request.getInputDate() :
				request.getEnteredAt();
		java.util.List<MonthlyWorkRequestStatisticsResponse> months = new java.util.ArrayList<>();
		for (int m = 1; m <= 12; m++) {
			final int selectedMonth = m;
			int quantity;
			if (customerMonthlyQuantityRepository != null) {
				Organization quantityOrganization = actor.getOrganization();
				if (quantityOrganization == null) {
					quantityOrganization = requests.stream()
							.map(WorkRequest::getOrganization)
							.filter(Objects::nonNull)
							.findFirst()
							.orElse(null);
				}
				if (quantityOrganization == null) {
					quantity = 0;
				} else {
					quantity = customerMonthlyQuantityRepository
							.findByOrganizationAndYearAndMonth(quantityOrganization, year, selectedMonth)
							.map(CustomerMonthlyQuantity::getQuantity).orElse(0);
				}
			} else {
				quantity = requests.stream()
						.filter(request -> quantityDate.apply(request) != null
								&& quantityDate.apply(request).getYear() == year
								&& quantityDate.apply(request).getMonthValue() == selectedMonth)
						.mapToInt(request -> request.getQuantity() == null ? 0 : request.getQuantity())
						.sum();
			}
			java.math.BigDecimal actual = requests.stream()
					.filter(request -> quantityDate.apply(request) != null
							&& quantityDate.apply(request).getYear() == year
							&& quantityDate.apply(request).getMonthValue() == selectedMonth)
					.map(this::sumActualHistoryHours)
					.reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
			java.math.BigDecimal standard = java.math.BigDecimal.valueOf(quantity * 160L);
			months.add(new MonthlyWorkRequestStatisticsResponse(m, quantity, actual, standard, standard.subtract(actual)));
		}
		if (month != null) {
			MonthlyWorkRequestStatisticsResponse selected = months.get(month - 1);
			return new WorkRequestStatisticsResponse(year, month, false, selected.quantity(),
					selected.actualTime(), selected.standardTime(), selected.difference(), java.util.List.of(selected));
		}
		int totalQuantity = months.stream().mapToInt(MonthlyWorkRequestStatisticsResponse::quantity).sum();
		java.math.BigDecimal totalActual = months.stream().map(MonthlyWorkRequestStatisticsResponse::actualTime)
				.reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
		java.math.BigDecimal totalStandard = months.stream().map(MonthlyWorkRequestStatisticsResponse::standardTime)
				.reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
		return new WorkRequestStatisticsResponse(year, null, true, totalQuantity, totalActual, totalStandard,
				totalStandard.subtract(totalActual), months);
	}

	@Transactional
	public Integer updateMonthlyQuantity(String email, UpdateCustomerMonthlyQuantityRequest request) {
		User actor = findUser(email);
		requireRole(actor, "CUSTOMER");
		Organization organization = actor.getOrganization();
		if (organization == null || organization.getOrganizationType() != OrganizationType.CUSTOMER) {
			throw new BusinessException("A customer organization is required", HttpStatus.FORBIDDEN);
		}
		if (customerMonthlyQuantityRepository == null) {
			throw new BusinessException("Monthly quantity storage is unavailable", HttpStatus.INTERNAL_SERVER_ERROR);
		}
		CustomerMonthlyQuantity quantity = customerMonthlyQuantityRepository
				.findByOrganizationAndYearAndMonth(organization, request.year(), request.month())
				.orElseGet(() -> CustomerMonthlyQuantity.builder()
						.organization(organization)
						.year(request.year())
						.month(request.month())
						.quantity(0)
						.build());
		quantity.setQuantity(request.quantity());
		return customerMonthlyQuantityRepository.save(quantity).getQuantity();
	}

	@Transactional(readOnly = true)
	public Page<WorkRequestResponse> listPaged(String email, WorkRequestStatus status, String keyword,
			Integer month, Integer year, Long assigneeId, String projectName, Pageable pageable) {
		User actor = findUser(email);
		Long organizationId = null;
		Long staffId = null;
		if (!hasRole(actor, "ADMIN")) {
			if (hasRole(actor, "CUSTOMER")) {
				organizationId = customerOrganizationId(actor);
			} else if (hasRole(actor, "STAFF")) {
				staffId = actor.getId();
		 } else {
				throw new BusinessException("User is not authorized to view work requests", HttpStatus.FORBIDDEN);
			}
		}
		String normalizedKeyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
		LocalDate startDate = month != null && year != null ? LocalDate.of(year, month, 1) : null;
		LocalDate endDate = startDate == null ? null : startDate.plusMonths(1);
		return workRequestRepository.searchPaged(organizationId, staffId, status, normalizedKeyword,
				startDate, endDate, assigneeId,
				projectName == null || projectName.isBlank() ? null : projectName.trim(), pageable)
				.map(request -> toResponseForActor(actor, request));
	}

	@Transactional(readOnly = true)
	public List<WorkRequestRevisionResponse> listRevisions(String email, Long requestId) {
		findAccessibleRequest(email, requestId);
		return revisionRepository.findAllByWorkRequestIdOrderByRevisionNumberDesc(requestId).stream()
				.map(mapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<WorkStatusHistoryResponse> listStatusHistory(String email, Long requestId) {
		findAccessibleRequest(email, requestId);
		return statusHistoryRepository.findAllByWorkRequestIdOrderByCreatedAtDesc(requestId).stream()
				.map(mapper::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public List<WorkRequestHistoryResponse> listHistory(String email, Long requestId) {
		User actor = findUser(email);
		findAccessibleRequest(actor, requestId);
		if (historyRepository == null) return List.of();
		return historyRepository.findAllByWorkRequestIdOrderByCreatedAtDesc(requestId).stream()
				.map(history -> {
					WorkRequestHistoryResponse response = mapper.toResponse(history);
					if (!hasRole(actor, "CUSTOMER")) return response;
					return new WorkRequestHistoryResponse(
							response.id(), response.workRequestId(), response.actorUserId(), response.actorName(),
							response.actorRole(), response.actionType(), response.inputDate(),
							response.desiredDeliveryDate(), response.progressStatus(), null, null, null, null,
							response.assigneeName(), response.changedFields(), response.createdAt());
				})
				.toList();
	}

	@Transactional(readOnly = true)
	public List<WorkRequestEventResponse> listEvents(String email, Long requestId) {
		User actor = findUser(email);
		findAccessibleRequest(actor, requestId);
		boolean canViewProcessing = hasRole(actor, "ADMIN") || hasRole(actor, "STAFF");
		return eventRepository.findAllByWorkRequestIdOrderByCreatedAtDesc(requestId).stream()
				.map(event -> {
					WorkRequestEventResponse response = mapper.toResponse(event);
					if (canViewProcessing) return response;
					Map<String, Object> safePayload = new LinkedHashMap<>(response.payload());
					safePayload.keySet().removeIf(key -> Set.of(
							"responsibleOp", "responsibleJp", "op", "jp",
							"estimatedHours", "confirmedHours", "estimatedHoursTotal",
							"confirmedHoursTotal", "processingContent", "agreedDeadline",
							"assigneeName", "statusBefore", "statusAfter", "oldStatus", "newStatus"
					).contains(key));
					return new WorkRequestEventResponse(response.id(), response.actorId(), response.actorName(),
							response.actorRole(), response.eventType(), safePayload, response.createdAt());
				})
				.toList();
	}

	@Transactional
	public void comment(String email, Long requestId, CommentWorkRequestRequest request) {
		User actor = findUser(email);
		WorkRequest workRequest = findAccessibleRequest(actor, requestId);
		String comment = request.comment().trim();
		recordEvent(workRequest, actor, EventType.COMMENTED, Map.of("comment", comment));
		Set<Long> notifiedUserIds = new java.util.HashSet<>();
		if (hasRole(actor, "CUSTOMER")) {
			notifyCompanyUsers(workRequest, NotificationType.COMMENTED,
					"顧客から連絡があります", comment);
		} else {
			notifyOnce(notifiedUserIds, workRequest.getRequestedBy(), workRequest, NotificationType.COMMENTED,
					"会社から回答があります", comment);
			for (WorkRequestStaff assignment : staffRepository.findAllByWorkRequestId(requestId)) {
				if (!actor.getId().equals(assignment.getStaff().getId())) {
					notifyOnce(notifiedUserIds, assignment.getStaff(), workRequest, NotificationType.COMMENTED,
							"会社から回答があります", comment);
				}
			}
		}
	}

	@Transactional
	public WorkRequestResponse update(String email, Long requestId, UpdateWorkRequestRequest request) {
		User actor = findUser(email);
		if (hasRole(actor, "ADMIN")) {
			return updateDesiredDeliveryDateAsAdmin(actor, requestId, request);
		}
		requireRole(actor, "CUSTOMER");
		WorkRequest workRequest = findAccessibleRequest(actor, requestId);
		if (workRequest.getStatus() != WorkRequestStatus.ATA_INPUT
				&& workRequest.getStatus() != WorkRequestStatus.ATA_CORRECTING
				&& workRequest.getStatus() != WorkRequestStatus.DTP_DELIVERED) {
			throw new BusinessException("This work request can no longer be edited");
		}
		if (request.requestCode() != null && !request.requestCode().trim().isBlank()
				&& !request.requestCode().trim().equals(workRequest.getRequestCode())
				&& workRequestRepository.findByRequestCode(request.requestCode().trim()).isPresent()) {
			throw new BusinessException("依頼番号は既に登録されています", HttpStatus.CONFLICT);
		}
		Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
		LocalDate previousAgreedDeadline = workRequest.getDeadline();
		LocalDate previousOriginalDeadline = workRequest.getOriginalDeadline();
		change(changes, "title", workRequest.getTitle(), request.title(), workRequest::setTitle, true);
		change(changes, "description", workRequest.getDescription(), request.description(), workRequest::setDescription, true);
		change(changes, "originalDeadline", workRequest.getOriginalDeadline(), request.deadline(), workRequest::setOriginalDeadline, false);
		change(changes, "requestCode", workRequest.getRequestCode(), normalize(request.requestCode()), workRequest::setRequestCode, false);
		change(changes, "department", workRequest.getDepartment(), normalize(request.department()), workRequest::setDepartment, false);
		change(changes, "deliveryFormat", workRequest.getDeliveryFormat(), request.deliveryFormat(), workRequest::setDeliveryFormat, false);
		change(changes, "note", workRequest.getNote(), normalize(request.note()), workRequest::setNote, false);
		change(changes, "projectName", workRequest.getProjectName(), normalize(request.projectName()),
				workRequest::setProjectName, false);
		change(changes, "workContent", workRequest.getWorkContent(), normalize(request.workContent()),
				workRequest::setWorkContent, false);
		change(changes, "businessDivisionName", workRequest.getBusinessDivisionName(),
				normalize(request.businessDivisionName()), workRequest::setBusinessDivisionName, false);
		change(changes, "departmentContactPerson", workRequest.getDepartmentContactPerson(),
				actor.getUsername(), workRequest::setDepartmentContactPerson, false);
		change(changes, "desiredDeliveryDate", workRequest.getDesiredDeliveryDate(), request.desiredDeliveryDate(),
				workRequest::setDesiredDeliveryDate, false);
		change(changes, "remarks", workRequest.getRemarks(), normalize(request.remarks()),
				workRequest::setRemarks, false);
		if (request.inputDate() != null) {
			change(changes, "inputDate", workRequest.getInputDate(), japanToday(),
					workRequest::setInputDate, false);
		}
		change(changes, "quantity", workRequest.getQuantity(), request.quantity(),
				workRequest::setQuantity, false);
		if (request.deadlineDatetime() != null) {
			change(changes, "desiredDeliveryDatetime", workRequest.getDesiredDeliveryDatetime(),
					request.deadlineDatetime(), workRequest::setDesiredDeliveryDatetime, false);
		}
		if (request.deadline() != null && previousOriginalDeadline != null
				&& Objects.equals(previousAgreedDeadline, previousOriginalDeadline)
				&& !Objects.equals(previousAgreedDeadline, request.deadline())) {
			change(changes, "deadline", previousAgreedDeadline, request.deadline(), workRequest::setDeadline, false);
		}
		if (changes.isEmpty()) {
			return mapper.toResponse(workRequest);
		}
		workRequest.setRevisionCount(workRequest.getRevisionCount() + 1);
		workRequestRepository.save(workRequest);
			workRequest.setUpdatedBy(actor);
			workRequestRepository.save(workRequest);
			saveHistory(workRequest, actor, "CUSTOMER", "UPDATE", changes);
			revisionRepository.save(WorkRequestRevision.builder()
				.workRequest(workRequest)
				.revisedBy(actor)
				.revisionNumber(workRequest.getRevisionCount())
				.changedFields(new LinkedHashMap<>(changes))
				.comment(request.comment())
				.build());
		Map<String, Object> revisionPayload = new LinkedHashMap<>();
		revisionPayload.put("revision", workRequest.getRevisionCount());
		revisionPayload.put("representativeName",
				workRequest.getDepartment() == null || workRequest.getDepartment().isBlank()
						? actor.getFullName() : workRequest.getDepartment());
		revisionPayload.put("requestCode", workRequest.getRequestCode());
		revisionPayload.put("changes", new LinkedHashMap<>(changes));
		recordEvent(workRequest, actor, EventType.REVISION_UPDATED, revisionPayload);
		notifyAssignees(workRequest, actor, NotificationType.NEW_REVISION, "Work request updated",
				"A customer updated request: " + workRequest.getTitle());
		notifyCompanyUsers(workRequest, NotificationType.NEW_REVISION, "顧客が依頼を修正しました",
				"顧客が依頼の修正を送信しました：" + workRequest.getTitle());
		if (changes.containsKey("deadline")) {
			recordEvent(workRequest, actor, EventType.DEADLINE_CHANGED, changes.get("deadline"));
		}
		return mapper.toResponse(workRequest);
	}

	private WorkRequestResponse updateDesiredDeliveryDateAsAdmin(User actor, Long requestId,
			UpdateWorkRequestRequest request) {
		if (request.title() != null || request.description() != null || request.deadline() != null
				|| request.requestCode() != null || request.department() != null || request.deliveryFormat() != null
				|| request.note() != null || request.st1() != null || request.inputDate() != null
				|| request.projectManagementNumber() != null || request.businessDivisionName() != null
				|| request.departmentContactPerson() != null || request.projectName() != null
				|| request.workContent() != null || request.fileType() != null || request.remarks() != null
				|| request.quantity() != null) {
			throw new BusinessException("Administrators may only update the desired delivery date", HttpStatus.FORBIDDEN);
		}
		if (request.desiredDeliveryDate() == null || request.deadlineDatetime() == null) {
			throw new BusinessException("A desired delivery date and time are required", HttpStatus.BAD_REQUEST);
		}

		WorkRequest workRequest = findById(requestId);
		Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
		change(changes, "desiredDeliveryDate", workRequest.getDesiredDeliveryDate(),
				request.desiredDeliveryDate(), workRequest::setDesiredDeliveryDate, false);
		change(changes, "desiredDeliveryDatetime", workRequest.getDesiredDeliveryDatetime(),
				request.deadlineDatetime(), workRequest::setDesiredDeliveryDatetime, false);
		if (changes.isEmpty()) {
			return mapper.toResponse(workRequest);
		}

		workRequest.setUpdatedBy(actor);
		workRequestRepository.save(workRequest);
		saveHistory(workRequest, actor, "STAFF", "UPDATE", changes);
		recordEvent(workRequest, actor, EventType.DEADLINE_CHANGED, changes);
		return mapper.toResponse(workRequest);
	}

	@Transactional
	public WorkRequestResponse updateStatus(String email, Long requestId, UpdateWorkRequestStatusRequest request) {
		User actor = findUser(email);
		WorkRequest workRequest;
		if (hasRole(actor, "CUSTOMER")) {
			workRequest = findAccessibleRequest(actor, requestId);
		} else {
			requireProductionRole(actor);
			workRequest = findById(requestId);
			requireStaffOrAdminCanUpdate(actor, workRequest);
		}
		WorkRequestStatus previousStatus = workRequest.getStatus();
		if (previousStatus == request.status()) {
			return mapper.toResponse(workRequest);
		}
		if (!isAllowedTransition(actor, workRequest, previousStatus, request.status())) {
			throw new BusinessException("The requested status transition is not allowed");
		}
		workRequest.setStatus(request.status());
		workRequestRepository.save(workRequest);
		workRequest.setUpdatedBy(actor);
		workRequest.setProgressStatus(request.status().name());
		if (hasRole(actor, "CUSTOMER") && isInternalCorrectionStatus(request.status())) {
			workRequest.setEstimatedHours(java.math.BigDecimal.ZERO);
			workRequest.setConfirmedHours(java.math.BigDecimal.ZERO);
			workRequest.setActualWorkHours(java.math.BigDecimal.ZERO);
		}
		workRequest.setCompanyInputDate(japanToday());
		workRequestRepository.save(workRequest);
		saveHistory(workRequest, actor, hasRole(actor, "CUSTOMER") ? "CUSTOMER" : "STAFF", "STATUS_UPDATE",
				Map.of("status", Map.of("old", previousStatus.name(), "new", request.status().name())));
		statusHistoryRepository.save(WorkStatusHistory.builder()
				.workRequest(workRequest).changedBy(actor).oldStatus(previousStatus).newStatus(request.status())
				.comment(request.comment()).build());
		EventType event = EventType.PROCESSING_UPDATED;
		Map<String, Object> statusPayload = new LinkedHashMap<>();
		statusPayload.put("oldStatus", previousStatus.name());
		statusPayload.put("newStatus", request.status().name());
		statusPayload.put("responsibleOp", workRequest.getOp());
		statusPayload.put("responsibleJp", workRequest.getJp());
		statusPayload.put("estimatedHoursTotal", workRequest.getEstimatedHours());
		statusPayload.put("confirmedHoursTotal", workRequest.getConfirmedHours());
		recordEvent(workRequest, actor, event, statusPayload);
		notifyStatusChange(workRequest, previousStatus, request.status());
		return mapper.toResponse(workRequest);
	}

	@Transactional
	public WorkRequestResponse updateProcessing(String email, Long requestId,
			UpdateWorkRequestProcessingRequest request) {
		User actor = findUser(email);
		requireProductionRole(actor);
		WorkRequest workRequest = findById(requestId);
		requireStaffOrAdminCanUpdate(actor, workRequest);

		WorkRequestStatus previousStatus = workRequest.getStatus();
		boolean statusChanged = previousStatus != request.status();
		if (previousStatus == WorkRequestStatus.DTP_DELIVERED
				&& request.status() == WorkRequestStatus.DTP_DELIVERED) {
			throw new BusinessException("納品済みの依頼は顧客確認後に更新できます");
		}
		if (request.jp() == null || request.jp().isBlank()
				|| request.op() == null || request.op().isBlank()
				|| request.estimatedHours() == null) {
			throw new BusinessException("JP、OP、推定時間は必須です");
		}
		if (statusChanged && !isAllowedTransition(actor, workRequest, previousStatus, request.status())) {
			throw new BusinessException("The requested status transition is not allowed");
		}

		Map<String, Map<String, Object>> changes = new LinkedHashMap<>();
		change(changes, "assigneeName", workRequest.getAssigneeName(), normalize(request.assigneeName()),
				workRequest::setAssigneeName, false);
		change(changes, "jp", workRequest.getJp(), normalize(request.jp()),
				workRequest::setJp, false);
		change(changes, "op", workRequest.getOp(), normalize(request.op()),
				workRequest::setOp, false);
		change(changes, "jpHours", workRequest.getJpHours(), request.jpHours(), workRequest::setJpHours, false);
		change(changes, "opHours", workRequest.getOpHours(), request.opHours(), workRequest::setOpHours, false);
		change(changes, "processingContent", workRequest.getProcessingContent(),
				normalize(request.processingContent()), workRequest::setProcessingContent, false);
		change(changes, "estimatedHours", workRequest.getEstimatedHours(), request.estimatedHours(),
				workRequest::setEstimatedHours, false);
		change(changes, "confirmedHours", workRequest.getConfirmedHours(), request.confirmedHours(),
				workRequest::setConfirmedHours, false);
		change(changes, "companyInputDate", workRequest.getCompanyInputDate(), japanToday(),
				workRequest::setCompanyInputDate, false);
		change(changes, "progressStatus", workRequest.getProgressStatus(), request.status().name(),
				workRequest::setProgressStatus, false);
		change(changes, "actualWorkHours", workRequest.getActualWorkHours(),
				request.confirmedHours(), workRequest::setActualWorkHours, false);

		if (statusChanged) {
			workRequest.setStatus(request.status());
		}
		if (changes.isEmpty() && !statusChanged) {
			return mapper.toResponse(workRequest);
		}

		workRequestRepository.save(workRequest);
		workRequest.setUpdatedBy(actor);
		workRequest.setProgressStatus(request.status().name());
		workRequest.setCompanyInputDate(japanToday());
		workRequest.setActualWorkHours(request.confirmedHours() == null
				? workRequest.getActualWorkHours() : request.confirmedHours());
		workRequestRepository.save(workRequest);
		saveHistory(workRequest, actor, "STAFF",
				statusChanged ? "STATUS_UPDATE" : "PROCESS_UPDATE", changes);
		if (statusChanged) {
			statusHistoryRepository.save(WorkStatusHistory.builder()
					.workRequest(workRequest).changedBy(actor).oldStatus(previousStatus)
					.newStatus(request.status()).comment(request.comment()).build());
		}

		Map<String, Object> payload = new LinkedHashMap<>();
		payload.putAll(changes);
		payload.put("statusBefore", previousStatus.name());
		payload.put("statusAfter", request.status().name());
		payload.put("estimatedHoursTotal", workRequest.getEstimatedHours());
		payload.put("confirmedHoursTotal", workRequest.getConfirmedHours());
		payload.put("responsibleOp", workRequest.getOp());
		payload.put("responsibleJp", workRequest.getJp());
		payload.put("responsibleName", java.util.stream.Stream.of(workRequest.getOp(), workRequest.getJp())
				.filter(Objects::nonNull).filter(value -> !value.isBlank()).findFirst().orElse("会社"));
		if (request.comment() != null && !request.comment().isBlank()) {
			payload.put("comment", request.comment().trim());
		}
		recordEvent(workRequest, actor,
				statusChanged ? EventType.PROCESSING_UPDATED : EventType.PROCESSING_UPDATED, payload);
		if (statusChanged) {
			notifyStatusChange(workRequest, previousStatus, request.status());
		} else {
			notificationService.create(workRequest.getRequestedBy(), workRequest, NotificationType.STATUS_CHANGED,
					"作業依頼が会社により更新されました",
					"会社が依頼の処理情報を更新しました：" + workRequest.getTitle());
		}
		return mapper.toResponse(workRequest);
	}

	@Transactional
	public void assignStaff(String email, Long requestId, Long staffId) {
		User actor = findUser(email);
		requireRole(actor, "ADMIN");
		WorkRequest workRequest = findById(requestId);
		User staff = userRepository.findById(staffId)
				.orElseThrow(() -> new ResourceNotFoundException("Staff member not found"));
		requireRole(staff, "STAFF");
		if (staff.getOrganization() == null || staff.getOrganization().getOrganizationType() != OrganizationType.PROVIDER) {
			throw new BusinessException("Staff must belong to a provider organization");
		}
		if (staffRepository.existsByWorkRequestIdAndStaffId(requestId, staffId)) {
			throw new BusinessException("Staff member is already assigned", HttpStatus.CONFLICT);
		}
		staffRepository.save(WorkRequestStaff.builder()
				.workRequest(workRequest).staff(staff).assignedBy(actor).build());
		recordEvent(workRequest, actor, EventType.STAFF_SELECTED, Map.of("staffId", staffId));
		notificationService.create(staff, workRequest, NotificationType.STATUS_CHANGED,
				"作業依頼が割り当てられました", "担当に割り当てられました：" + workRequest.getTitle());
	}

	@Transactional
	public void removeStaff(String email, Long requestId, Long staffId) {
		User actor = findUser(email);
		requireRole(actor, "ADMIN");
		WorkRequest workRequest = findById(requestId);
		WorkRequestStaff assignment = staffRepository.findByWorkRequestIdAndStaffId(requestId, staffId)
				.orElseThrow(() -> new ResourceNotFoundException("Staff assignment not found"));
		staffRepository.delete(assignment);
		recordEvent(workRequest, actor, EventType.STAFF_REMOVED, Map.of("staffId", staffId));
		notificationService.create(assignment.getStaff(), workRequest, NotificationType.STATUS_CHANGED,
				"作業依頼の割り当てが解除されました", "担当から解除されました：" + workRequest.getTitle());
	}

	private java.math.BigDecimal sumActualHistoryHours(WorkRequest workRequest) {
		if (historyRepository == null) {
			return workRequest.getActualWorkHours() == null
					? (workRequest.getConfirmedHours() == null
							? java.math.BigDecimal.ZERO : workRequest.getConfirmedHours())
					: workRequest.getActualWorkHours();
		}
		java.math.BigDecimal total = java.math.BigDecimal.ZERO;
		for (WorkRequestHistory history : historyRepository.findAllByWorkRequestIdOrderByCreatedAtDesc(workRequest.getId())) {
			if (!"PROCESS_UPDATE".equals(history.getActionType())
					&& !"STATUS_UPDATE".equals(history.getActionType())) continue;
			Map<String, Object> changedFields = history.getChangedFields();
			if (changedFields == null) continue;
			Object value = changedFields.get("confirmedHours");
			if (value == null) value = changedFields.get("actualWorkHours");
			if (value instanceof Map<?, ?> change) value = change.get("new");
			java.math.BigDecimal hours = null;
			if (value instanceof Number number) {
				hours = java.math.BigDecimal.valueOf(number.doubleValue());
			} else if (value instanceof String text && !text.isBlank()) {
				try {
					hours = new java.math.BigDecimal(text.trim());
				} catch (NumberFormatException ignored) {
					hours = null;
				}
			}
			if (hours != null) total = total.add(hours);
		}
		return total;
	}

	private boolean isInternalCorrectionStatus(WorkRequestStatus status) {
		return status == WorkRequestStatus.ATA_INTERNAL_1
				|| status == WorkRequestStatus.ATA_INTERNAL_2
				|| status == WorkRequestStatus.ATA_INTERNAL_3
				|| status == WorkRequestStatus.ATA_INTERNAL_4;
	}

	private WorkRequestResponse toResponseForActor(User actor, WorkRequest workRequest) {
		WorkRequestResponse response = mapper.toResponse(workRequest);
		boolean canViewProcessing = hasRole(actor, "ADMIN") || hasRole(actor, "STAFF");
		String assigneeName = response.assigneeName();
		if (assigneeName == null || assigneeName.isBlank()) {
			assigneeName = staffRepository.findAllByWorkRequestId(workRequest.getId()).stream()
					.map(assignment -> assignment.getStaff().getFullName())
					.filter(Objects::nonNull)
					.filter(name -> !name.isBlank())
					.findFirst()
					.orElse(null);
		}
		return new WorkRequestResponse(response.id(), response.organizationId(), response.requestedById(),
				response.title(), response.description(), response.requestCode(), response.enteredAt(),
				response.department(), response.deliveryFormat(), assigneeName, response.jp(), response.op(),
				response.processingContent(), response.note(), response.status(), response.deadline(), response.originalDeadline(),
				response.revisionCount(), response.estimatedHours(), response.confirmedHours(), response.createdAt(), response.updatedAt(),
				response.st1(), response.inputDate(), response.projectManagementNumber(),
				response.businessDivisionName(), response.departmentContactPerson(), response.projectName(),
				response.workContent(), response.fileType(), response.desiredDeliveryDate(), response.remarks(),
				response.progressStatus(), response.companyInputDate(), response.jpHours(), response.opHours(),
				workRequest.getActualWorkHours(),
				response.createdById(), response.updatedById(), response.createdByName(), response.updatedByName(),
				response.desiredDeliveryDatetime(), workRequest.getQuantity(),
				workRequest.getRequestedBy() == null ? null : workRequest.getRequestedBy().getUsername());
	}

	private Map<String, Object> changeValue(Object oldValue, Object newValue) {
		Map<String, Object> value = new LinkedHashMap<>();
		value.put("old", oldValue);
		value.put("new", newValue);
		return value;
	}

	private void saveHistory(WorkRequest workRequest, User actor, String actorRole,
			String actionType, Map<String, ?> changedFields) {
		if (historyRepository == null) return;
		String assigneeName = workRequest.getAssigneeName();
		if (assigneeName == null || assigneeName.isBlank()) {
			assigneeName = staffRepository.findAllByWorkRequestId(workRequest.getId()).stream()
					.map(assignment -> assignment.getStaff().getFullName())
					.filter(Objects::nonNull)
					.filter(name -> !name.isBlank())
					.findFirst()
					.orElse(actor.getFullName());
		}
		Map<String, Object> snapshot = changedFields == null ? null : new LinkedHashMap<>();
		if (changedFields != null) snapshot.putAll(changedFields);
		historyRepository.save(WorkRequestHistory.builder()
				.workRequest(workRequest)
				.actorUser(actor)
				.actorRole(actorRole)
				.actionType(actionType)
				.inputDate("CUSTOMER".equals(actorRole) ? workRequest.getInputDate() : workRequest.getCompanyInputDate())
				.desiredDeliveryDate(workRequest.getDesiredDeliveryDate())
				.progressStatus(workRequest.getProgressStatus())
				.estimatedHours(workRequest.getEstimatedHours())
				.actualWorkHours(workRequest.getActualWorkHours())
				.jpHours(workRequest.getJpHours())
				.opHours(workRequest.getOpHours())
				.assigneeName(assigneeName)
				.changedFields(snapshot)
				.build());
	}

	private WorkRequest findAccessibleRequest(String email, Long requestId) {
		return findAccessibleRequest(findUser(email), requestId);
	}

	private WorkRequest findAccessibleRequest(User actor, Long requestId) {
		WorkRequest workRequest = findById(requestId);
		if (hasRole(actor, "ADMIN")) {
			return workRequest;
		}
		if (hasRole(actor, "CUSTOMER") && actor.getOrganization() != null
				&& Objects.equals(actor.getOrganization().getId(), workRequest.getOrganization().getId())) {
			return workRequest;
		}
		if (hasRole(actor, "STAFF")) {
			return workRequest;
		}
		throw new ResourceNotFoundException("Work request not found");
	}

	private WorkRequest findById(Long requestId) {
		return workRequestRepository.findById(requestId)
				.orElseThrow(() -> new ResourceNotFoundException("Work request not found"));
	}

	private User findUser(String email) {
		return userRepository.findByEmailIgnoreCase(email)
				.or(() -> userRepository.findByUsernameIgnoreCase(email))
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	private Long customerOrganizationId(User actor) {
		if (actor.getOrganization() == null || actor.getOrganization().getOrganizationType() != OrganizationType.CUSTOMER) {
			throw new BusinessException("A customer organization is required", HttpStatus.FORBIDDEN);
		}
		return actor.getOrganization().getId();
	}

	private void requireRole(User user, String roleName) {
		if (!hasRole(user, roleName)) {
			throw new BusinessException("User is not authorized to perform this operation", HttpStatus.FORBIDDEN);
		}
	}

	private void requireProductionRole(User user) {
		if (!hasRole(user, "ADMIN") && !hasRole(user, "STAFF")) {
			throw new BusinessException("Company access is required", HttpStatus.FORBIDDEN);
		}
	}

	private void requireStaffOrAdminCanUpdate(User actor, WorkRequest workRequest) {
		if (hasRole(actor, "ADMIN")) {
			return;
		}
		if (!hasRole(actor, "STAFF")) {
			throw new ResourceNotFoundException("Work request not found");
		}
	}

	private String normalize(String value) {
		return value == null || value.isBlank() ? null : value.trim();
	}

	private boolean hasRole(User user, String roleName) {
		return user.getRoles().stream().anyMatch(role -> roleName.equals(role.getName()));
	}

	private boolean isAllowedTransition(User actor, WorkRequest workRequest, WorkRequestStatus current,
			WorkRequestStatus next) {
		if (hasRole(actor, "CUSTOMER")) {
			if (!isAtaStatus(next)) {
				return false;
			}
			long deliveredCount = statusHistoryRepository
					.findAllByWorkRequestIdOrderByCreatedAtDesc(workRequest.getId()).stream()
					.filter(history -> history.getNewStatus() == WorkRequestStatus.DTP_DELIVERED).count();
			if (current == WorkRequestStatus.ATA_INPUT) {
				return false;
			}
			if (current == WorkRequestStatus.DTP_DELIVERED) {
				if (next == WorkRequestStatus.ATA_COMPLETED && deliveredCount >= 1) {
					return true;
				}
				return next == WorkRequestStatus.ATA_CORRECTING && deliveredCount <= 4;
			}
			if (current == WorkRequestStatus.ATA_CORRECTING) {
				return switch ((int) deliveredCount) {
					case 1 -> next == WorkRequestStatus.ATA_INTERNAL_1;
					case 2 -> next == WorkRequestStatus.ATA_INTERNAL_2;
					case 3 -> next == WorkRequestStatus.ATA_INTERNAL_3;
					case 4 -> next == WorkRequestStatus.ATA_INTERNAL_4;
					default -> false;
				};
			}
			return false;
		}

		if (!hasRole(actor, "ADMIN") && !hasRole(actor, "STAFF")) {
			return false;
		}
		if (!isDtpStatus(next)) {
			return false;
		}
		if (current == WorkRequestStatus.ATA_INPUT
				|| current == WorkRequestStatus.ATA_INTERNAL_1
				|| current == WorkRequestStatus.ATA_INTERNAL_2
				|| current == WorkRequestStatus.ATA_INTERNAL_3
				|| current == WorkRequestStatus.ATA_INTERNAL_4) {
			return next == WorkRequestStatus.DTP_RECEIVED_PENDING;
		}
		return switch (current) {
			case DTP_RECEIVED_PENDING -> next == WorkRequestStatus.DTP_IN_PROGRESS;
			case DTP_IN_PROGRESS -> next == WorkRequestStatus.DTP_DELIVERED;
			default -> false;
		};
	}

	private boolean isAtaStatus(WorkRequestStatus status) {
		return status == WorkRequestStatus.ATA_INPUT
				|| status == WorkRequestStatus.ATA_CORRECTING
				|| status == WorkRequestStatus.ATA_INTERNAL_1
				|| status == WorkRequestStatus.ATA_INTERNAL_2
				|| status == WorkRequestStatus.ATA_INTERNAL_3
				|| status == WorkRequestStatus.ATA_INTERNAL_4
				|| status == WorkRequestStatus.ATA_COMPLETED;
	}

	private boolean isDtpStatus(WorkRequestStatus status) {
		return status == WorkRequestStatus.DTP_RECEIVED_PENDING
				|| status == WorkRequestStatus.DTP_IN_PROGRESS
				|| status == WorkRequestStatus.DTP_DELIVERED;
	}

	private void recordEvent(WorkRequest workRequest, User actor, EventType eventType, Map<String, ?> payload) {
		Map<String, Object> eventPayload = new LinkedHashMap<>();
		eventPayload.putAll(payload);
		eventRepository.save(WorkRequestEvent.builder()
				.workRequest(workRequest).actor(actor).eventType(eventType).payload(eventPayload).build());
	}

	private void notifyStatusChange(WorkRequest workRequest, WorkRequestStatus oldStatus,
			WorkRequestStatus newStatus) {
		String message = "作業依頼のステータスが " + statusLabel(oldStatus) + " から "
				+ statusLabel(newStatus) + " に変更されました";
		Set<Long> notifiedUserIds = new java.util.HashSet<>();
		notifyOnce(notifiedUserIds, workRequest.getRequestedBy(), workRequest, NotificationType.STATUS_CHANGED,
				"作業依頼のステータスが変更されました", message);
		for (WorkRequestStaff assignment : staffRepository.findAllByWorkRequestId(workRequest.getId())) {
			notifyOnce(notifiedUserIds, assignment.getStaff(), workRequest, NotificationType.STATUS_CHANGED,
					"作業依頼のステータスが変更されました", message);
		}
	}

	private String statusLabel(WorkRequestStatus status) {
		return switch (status) {
			case ATA_INPUT -> "受付済み";
			case ATA_CORRECTING -> "差し戻し";
			case ATA_INTERNAL_1 -> "内校１";
			case ATA_INTERNAL_2 -> "内校２";
			case ATA_INTERNAL_3 -> "内校３";
			case ATA_INTERNAL_4 -> "内校４";
			case ATA_COMPLETED -> "完了";
			case DTP_RECEIVED_PENDING -> "受注済み";
			case DTP_IN_PROGRESS -> "対応中";
			case DTP_DELIVERED -> "納品済み";
		};
	}

	private void notifyAssignees(WorkRequest workRequest, User actor, NotificationType type, String title,
			String message) {
		for (WorkRequestStaff assignment : staffRepository.findAllByWorkRequestId(workRequest.getId())) {
			if (!assignment.getStaff().getId().equals(actor.getId())) {
				notificationService.create(assignment.getStaff(), workRequest, type, title, message);
			}
		}
	}

	private void notifyCompanyUsers(WorkRequest workRequest, NotificationType type, String title, String message) {
		Set<Long> recipientIds = new java.util.HashSet<>();
		for (String role : List.of("ADMIN", "STAFF")) {
			for (User recipient : userRepository.findAllByRoles_Name(role)) {
				if (recipientIds.add(recipient.getId())) {
					notificationService.create(recipient, workRequest, type, title, message);
				}
			}
		}
	}

	private void notifyOnce(Set<Long> notifiedUserIds, User recipient, WorkRequest workRequest,
			NotificationType type, String title, String message) {
		if (notifiedUserIds.add(recipient.getId())) {
			notificationService.create(recipient, workRequest, type, title, message);
		}
	}

	private <T> void change(Map<String, Map<String, Object>> changes, String name, T oldValue, T newValue,
			java.util.function.Consumer<T> setter, boolean trim) {
		if (newValue == null) {
			return;
		}
		T updatedValue = newValue;
		if (trim && newValue instanceof String stringValue) {
			@SuppressWarnings("unchecked")
			T trimmedValue = (T) stringValue.trim();
			updatedValue = trimmedValue;
		}
		if (!Objects.equals(oldValue, updatedValue)) {
			Map<String, Object> values = new LinkedHashMap<>();
			values.put("old", oldValue);
			values.put("new", updatedValue);
			changes.put(name, values);
			setter.accept(updatedValue);
		}
	}
}