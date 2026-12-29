package com.ata.workmanagement.config;

import com.ata.workmanagement.common.enums.AccountStatus;
import com.ata.workmanagement.common.enums.ConfirmationType;
import com.ata.workmanagement.common.enums.FileFormat;
import com.ata.workmanagement.common.enums.NotificationType;
import com.ata.workmanagement.common.enums.OrganizationType;
import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.entity.Deliverable;
import com.ata.workmanagement.entity.MonthlyCapacity;
import com.ata.workmanagement.entity.Notification;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.entity.StaffCategory;
import com.ata.workmanagement.entity.TimeEntry;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.entity.WorkEstimate;
import com.ata.workmanagement.entity.WorkHourConfirmation;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.entity.WorkRequestStaff;
import com.ata.workmanagement.entity.WorkStatusHistory;
import com.ata.workmanagement.repository.DeliverableRepository;
import com.ata.workmanagement.repository.MonthlyCapacityRepository;
import com.ata.workmanagement.repository.NotificationRepository;
import com.ata.workmanagement.repository.OrganizationRepository;
import com.ata.workmanagement.repository.RoleRepository;
import com.ata.workmanagement.repository.StaffCategoryRepository;
import com.ata.workmanagement.repository.TimeEntryRepository;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.repository.WorkEstimateRepository;
import com.ata.workmanagement.repository.WorkHourConfirmationRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import com.ata.workmanagement.repository.WorkRequestStaffRepository;
import com.ata.workmanagement.repository.WorkStatusHistoryRepository;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("dev")
public class DemoDataInitializer implements ApplicationRunner {

	private final boolean enabled;
	private final String password;
	private final OrganizationRepository organizationRepository;
	private final RoleRepository roleRepository;
	private final StaffCategoryRepository staffCategoryRepository;
	private final UserRepository userRepository;
	private final WorkRequestRepository workRequestRepository;
	private final WorkRequestStaffRepository workRequestStaffRepository;
	private final WorkEstimateRepository workEstimateRepository;
	private final WorkStatusHistoryRepository workStatusHistoryRepository;
	private final TimeEntryRepository timeEntryRepository;
	private final DeliverableRepository deliverableRepository;
	private final WorkHourConfirmationRepository workHourConfirmationRepository;
	private final MonthlyCapacityRepository monthlyCapacityRepository;
	private final NotificationRepository notificationRepository;
	private final PasswordEncoder passwordEncoder;

	public DemoDataInitializer(@Value("${app.demo-data.enabled:false}") boolean enabled,
			@Value("${app.demo-data.password:}") String password, OrganizationRepository organizationRepository,
			RoleRepository roleRepository, StaffCategoryRepository staffCategoryRepository, UserRepository userRepository,
			WorkRequestRepository workRequestRepository, WorkRequestStaffRepository workRequestStaffRepository,
			WorkEstimateRepository workEstimateRepository, WorkStatusHistoryRepository workStatusHistoryRepository,
			TimeEntryRepository timeEntryRepository, DeliverableRepository deliverableRepository,
			WorkHourConfirmationRepository workHourConfirmationRepository,
			MonthlyCapacityRepository monthlyCapacityRepository, NotificationRepository notificationRepository,
			PasswordEncoder passwordEncoder) {
		this.enabled = enabled;
		this.password = password;
		this.organizationRepository = organizationRepository;
		this.roleRepository = roleRepository;
		this.staffCategoryRepository = staffCategoryRepository;
		this.userRepository = userRepository;
		this.workRequestRepository = workRequestRepository;
		this.workRequestStaffRepository = workRequestStaffRepository;
		this.workEstimateRepository = workEstimateRepository;
		this.workStatusHistoryRepository = workStatusHistoryRepository;
		this.timeEntryRepository = timeEntryRepository;
		this.deliverableRepository = deliverableRepository;
		this.workHourConfirmationRepository = workHourConfirmationRepository;
		this.monthlyCapacityRepository = monthlyCapacityRepository;
		this.notificationRepository = notificationRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments arguments) {
		if (!enabled) {
			return;
		}
		validatePassword();

		Role adminRole = getOrCreateRole("ADMIN", "システム管理者");
		Role customerRole = getOrCreateRole("CUSTOMER", "顧客組織のユーザー");
		Role staffRole = getOrCreateRole("STAFF", "プロバイダー組織の従業員");
		StaffCategory japaneseCategory = getOrCreateStaffCategory("JAPANESE", "日本語");
		StaffCategory technicalCategory = getOrCreateStaffCategory("TECHNICAL", "技術");

		Organization customerOrganization = getOrCreateOrganization("株式会社サンプル", OrganizationType.CUSTOMER,
				"デザイン・広報部", "ata-demo@ata-dtp.test");
		Organization providerOrganization = getOrCreateOrganization("DTP+株式会社", OrganizationType.PROVIDER,
			 "制作部", "dtp-demo@ata-dtp.test");

		User admin = getOrCreateUser("admin.demo@ata-dtp.test", "田中 太郎", providerOrganization,
				adminRole, Set.of());
		User customer = getOrCreateUser("customer.demo@ata-dtp.test", "佐藤 花子", customerOrganization,
				customerRole, Set.of());
		User japaneseStaff = getOrCreateUser("staff.jp.demo@ata-dtp.test", "高橋 美咲", providerOrganization,
				staffRole, Set.of(japaneseCategory));
		User technicalStaff = getOrCreateUser("staff.tech.demo@ata-dtp.test", "山田 翔", providerOrganization,
				staffRole, Set.of(technicalCategory));

		getOrCreateWorkRequest(customerOrganization, customer,
				"夏季キャンペーンのデザイン", "夏季キャンペーン向けのSNS画像、バナー、および広告資料を制作します。",
				WorkRequestStatus.ATA_INPUT, LocalDate.now().plusDays(14), null, BigDecimal.ZERO);
		WorkRequest inProgressRequest = getOrCreateWorkRequest(customerOrganization, customer,
				"製品カタログのローカライズ", "カタログを日本語に翻訳し、日本市場向けの技術レイアウトを作成します。",
				WorkRequestStatus.DTP_IN_PROGRESS, LocalDate.now().plusDays(7), new BigDecimal("18.00"), BigDecimal.ZERO);
		WorkRequest deliveredRequest = getOrCreateWorkRequest(customerOrganization, customer,
				"会社案内資料のデザイン", "会社の実績や強みを紹介する、ビジネス向けのプレゼンテーション資料を制作します。",
				WorkRequestStatus.DTP_DELIVERED, LocalDate.now().minusDays(1), new BigDecimal("10.00"),
				new BigDecimal("8.50"));

		seedAssignment(inProgressRequest, japaneseStaff, admin);
		seedAssignment(inProgressRequest, technicalStaff, admin);
		seedAssignment(deliveredRequest, technicalStaff, admin);
		seedEstimate(inProgressRequest, admin, new BigDecimal("18.00"), "カタログローカライズの見積");
		seedEstimate(deliveredRequest, admin, new BigDecimal("10.00"), "会社案内資料の見積");
		seedStatus(inProgressRequest, admin, WorkRequestStatus.DTP_RECEIVED_PENDING, "会社が依頼を受領しました");
		seedStatus(inProgressRequest, admin, WorkRequestStatus.DTP_IN_PROGRESS, "制作を開始しました");
		seedStatus(deliveredRequest, admin, WorkRequestStatus.DTP_DELIVERED, "顧客へ納品しました");
		seedTimeEntry(inProgressRequest, japaneseStaff, new BigDecimal("3.50"), "日本語訳を確認");
		seedTimeEntry(inProgressRequest, technicalStaff, new BigDecimal("2.00"), "技術レイアウトを作成");
		seedTimeEntry(deliveredRequest, technicalStaff, new BigDecimal("8.50"), "会社案内資料を制作");
		seedDeliverable(deliveredRequest, technicalStaff);
		seedConfirmation(deliveredRequest, admin);
		seedMonthlyCapacity();
		seedNotification(customer, inProgressRequest);
	}

	private void validatePassword() {
		if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new IllegalStateException("DEMO_DATA_PASSWORD must be at least 12 characters and at most 72 UTF-8 bytes");
		}
	}

	private Role getOrCreateRole(String name, String description) {
		return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(
				Role.builder().name(name).description(description).build()));
	}

	private StaffCategory getOrCreateStaffCategory(String code, String name) {
		return staffCategoryRepository.findByCategoryCode(code).orElseGet(() -> staffCategoryRepository.save(
				StaffCategory.builder().categoryCode(code).name(name).build()));
	}

	private Organization getOrCreateOrganization(String name, OrganizationType type, String contact, String email) {
		Organization organization = organizationRepository.findFirstByNameAndOrganizationType(name, type).orElse(null);
		if (organization == null && name.equals("株式会社サンプル")) {
			organization = organizationRepository.findFirstByNameAndOrganizationType("ATA Demo Customer", type)
					.or(() -> organizationRepository.findFirstByNameAndOrganizationType("Công ty ATA Việt Nam", type))
					.orElse(null);
		}
		if (organization == null && name.equals("DTP+株式会社")) {
			organization = organizationRepository.findFirstByNameAndOrganizationType("DTP+ Demo Provider", type)
					.or(() -> organizationRepository.findFirstByNameAndOrganizationType("DTP+ Việt Nam", type))
					.orElse(null);
		}
		if (organization == null) {
			return organizationRepository.save(Organization.builder().name(name).organizationType(type)
					.departmentContact(contact).email(email).build());
		}
		organization.setName(name);
		organization.setDepartmentContact(contact);
		organization.setEmail(email);
		return organizationRepository.save(organization);
	}

	private User getOrCreateUser(String email, String fullName, Organization organization, Role role,
			Set<StaffCategory> staffCategories) {
		return userRepository.findByEmailIgnoreCase(email).map(existing -> {
			Set<String> existingRoles = existing.getRoles().stream().map(Role::getName).collect(Collectors.toSet());
			Set<String> expectedCategories = staffCategories.stream().map(StaffCategory::getCategoryCode)
					.collect(Collectors.toSet());
			Set<String> existingCategories = existing.getStaffCategories().stream().map(StaffCategory::getCategoryCode)
					.collect(Collectors.toSet());
			if (existing.getOrganization() == null || !existing.getOrganization().getId().equals(organization.getId())
					|| !existingRoles.equals(Set.of(role.getName())) || !existingCategories.equals(expectedCategories)
					|| existing.getAccountStatus() != AccountStatus.ACTIVE) {
				throw new IllegalStateException("Existing account conflicts with development demo account: " + email);
			}
			existing.setFullName(fullName);
			existing.setOrganization(organization);
			if (existing.getUsername() == null || existing.getUsername().isBlank()) {
				existing.setUsername(email.substring(0, email.indexOf('@')));
			}
			return existing;
		}).orElseGet(() -> userRepository.save(User.builder().fullName(fullName).email(email)
				.username(email.substring(0, email.indexOf('@')))
				.passwordHash(passwordEncoder.encode(password)).accountStatus(AccountStatus.ACTIVE)
				.organization(organization).roles(new HashSet<>(Set.of(role)))
				.staffCategories(new HashSet<>(staffCategories)).build()));
	}

	private WorkRequest getOrCreateWorkRequest(Organization organization, User requestedBy, String title,
			String description, WorkRequestStatus status, LocalDate deadline, BigDecimal estimatedHours,
			BigDecimal confirmedHours) {
		WorkRequest request = workRequestRepository.findFirstByTitleAndOrganizationId(title, organization.getId()).orElse(null);
		if (request == null) {
			String[] oldTitles = title.equals("夏季キャンペーンのデザイン")
					? new String[]{"Summer Campaign Design Package", "Thiết kế chiến dịch mùa hè"}
					: title.equals("製品カタログのローカライズ")
						? new String[]{"Product Catalog Localization", "Địa phương hóa catalogue sản phẩm"}
						: title.equals("会社案内資料のデザイン")
							? new String[]{"Corporate Profile Presentation", "Thiết kế hồ sơ năng lực công ty"} : new String[0];
			for (String oldTitle : oldTitles) {
				request = workRequestRepository.findFirstByTitleAndOrganizationId(oldTitle, organization.getId()).orElse(null);
				if (request != null) break;
			}
		}
		if (request == null) {
			return workRequestRepository.save(WorkRequest.builder().organization(organization).requestedBy(requestedBy)
					.title(title).description(description).status(status).deadline(deadline).revisionCount(0)
					.estimatedHours(estimatedHours).confirmedHours(confirmedHours).build());
		}
		request.setTitle(title);
		request.setDescription(description);
		request.setStatus(status);
		request.setDeadline(deadline);
		request.setEstimatedHours(estimatedHours);
		request.setConfirmedHours(confirmedHours);
		return workRequestRepository.save(request);
	}

	private void seedAssignment(WorkRequest request, User staff, User assignedBy) {
		if (!workRequestStaffRepository.existsByWorkRequestIdAndStaffId(request.getId(), staff.getId())) {
			workRequestStaffRepository.save(WorkRequestStaff.builder().workRequest(request).staff(staff)
					.assignedBy(assignedBy).build());
		}
	}

	private void seedEstimate(WorkRequest request, User estimatedBy, BigDecimal hours, String notes) {
		if (!workEstimateRepository.existsByWorkRequestIdAndNotes(request.getId(), notes)) {
			workEstimateRepository.save(WorkEstimate.builder().workRequest(request).estimatedBy(estimatedBy)
					.estimatedHours(hours).notes(notes).build());
		}
	}

	private void seedStatus(WorkRequest request, User changedBy, WorkRequestStatus newStatus, String comment) {
		if (!workStatusHistoryRepository.existsByWorkRequestIdAndNewStatusAndComment(request.getId(), newStatus, comment)) {
			workStatusHistoryRepository.save(WorkStatusHistory.builder().workRequest(request).changedBy(changedBy)
					.oldStatus(null).newStatus(newStatus).comment(comment).build());
		}
	}

	private void seedTimeEntry(WorkRequest request, User staff, BigDecimal hours, String description) {
		LocalDate workDate = LocalDate.now();
		if (!timeEntryRepository.existsByWorkRequestIdAndUserIdAndWorkDateAndDescription(request.getId(), staff.getId(),
				workDate, description)) {
			timeEntryRepository.save(TimeEntry.builder().workRequest(request).user(staff).workDate(workDate).hours(hours)
					.description(description).build());
		}
	}

	private void seedDeliverable(WorkRequest request, User recordedBy) {
		String name = "会社案内資料_final.pptx";
		if (!deliverableRepository.existsByWorkRequestIdAndName(request.getId(), name)) {
			deliverableRepository.save(Deliverable.builder().workRequest(request).recordedBy(recordedBy).name(name)
					.description("デモ成果物です。実ファイルはシステムに保存されていません。")
					.fileFormat(FileFormat.PPTX).build());
		}
	}

	private void seedConfirmation(WorkRequest request, User confirmedBy) {
		if (!workHourConfirmationRepository.existsByWorkRequestIdAndConfirmationType(request.getId(),
				ConfirmationType.INITIAL)) {
			workHourConfirmationRepository.save(WorkHourConfirmation.builder().workRequest(request)
					.confirmedBy(confirmedBy).hours(new BigDecimal("8.50")).confirmationType(ConfirmationType.INITIAL)
					.note("初期作業時間を確定").build());
		}
	}

	private void seedMonthlyCapacity() {
		LocalDate month = LocalDate.now().withDayOfMonth(1);
		if (monthlyCapacityRepository.findByCapacityMonth(month).isEmpty()) {
			monthlyCapacityRepository.save(MonthlyCapacity.builder().capacityMonth(month).staffCount(2)
					.hoursPerPerson(new BigDecimal("160.00")).build());
		}
	}

	private void seedNotification(User user, WorkRequest request) {
		String title = "制作を開始しました：カタログのローカライズ";
		if (!notificationRepository.existsByUserIdAndWorkRequestIdAndTitle(user.getId(), request.getId(), title)) {
			notificationRepository.save(Notification.builder().user(user).workRequest(request)
					.notificationType(NotificationType.STATUS_CHANGED).title(title)
					.message("DTP+チームが依頼の処理を開始しました。").read(false).build());
		}
	}
}