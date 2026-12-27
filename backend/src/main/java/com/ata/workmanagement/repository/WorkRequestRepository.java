package com.ata.workmanagement.repository;

import com.ata.workmanagement.common.enums.WorkRequestStatus;
import com.ata.workmanagement.entity.WorkRequest;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkRequestRepository extends JpaRepository<WorkRequest, Long> {

	@Query("select distinct request from WorkRequest request "
			+ "where (:organizationId is null or request.organization.id = :organizationId) "
			+ "and (:staffId is null or exists (select 1 from WorkRequestStaff assignment "
			+ "where assignment.workRequest.id = request.id and assignment.staff.id = :staffId)) "
			+ "and (:status is null or request.status = :status) "
			+ "and (:keyword is null or lower(coalesce(request.projectManagementNumber, request.requestCode, '')) like lower(concat('%', :keyword, '%')) "
			+ "or lower(coalesce(request.businessDivisionName, request.department, '')) like lower(concat('%', :keyword, '%')) "
			+ "or lower(coalesce(request.departmentContactPerson, request.assigneeName, '')) like lower(concat('%', :keyword, '%')) "
			+ "or lower(coalesce(request.projectName, request.title, '')) like lower(concat('%', :keyword, '%')) "
			+ "or lower(coalesce(request.workContent, request.description, '')) like lower(concat('%', :keyword, '%'))) "
			+ "and (:projectName is null or lower(coalesce(request.projectName, request.title, '')) like lower(concat('%', :projectName, '%'))) "
			+ "and (:assigneeId is null or exists (select 1 from WorkRequestStaff selectedAssignment "
			+ "where selectedAssignment.workRequest.id = request.id and selectedAssignment.staff.id = :assigneeId) "
			+ "or request.assigneeName = (select staff.fullName from User staff where staff.id = :assigneeId)) "
			+ "and (:startDate is null or coalesce(request.inputDate, request.enteredAt) >= :startDate) "
			+ "and (:endDate is null or coalesce(request.inputDate, request.enteredAt) < :endDate)")
	Page<WorkRequest> searchPaged(@Param("organizationId") Long organizationId,
			@Param("staffId") Long staffId, @Param("status") WorkRequestStatus status,
			@Param("keyword") String keyword, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate, @Param("assigneeId") Long assigneeId,
			@Param("projectName") String projectName, Pageable pageable);

	Optional<WorkRequest> findFirstByTitleAndOrganizationId(String title, Long organizationId);

	Optional<WorkRequest> findByRequestCode(String requestCode);

	List<WorkRequest> findAllByOrganizationIdOrderByCreatedAtDesc(Long organizationId);

	List<WorkRequest> findAllByOrganizationIdAndStatusOrderByCreatedAtDesc(Long organizationId, WorkRequestStatus status);

	long countByStatus(WorkRequestStatus status);

	@Query("select distinct request from WorkRequest request left join WorkRequestStaff assignment "
			+ "on assignment.workRequest = request "
			+ "where (:organizationId is null or request.organization.id = :organizationId) "
			+ "and (:staffId is null or assignment.staff.id = :staffId) "
			+ "and (:status is null or request.status = :status) "
			+ "and (:title is null or lower(request.title) like lower(concat('%', :title, '%'))) "
			+ "order by request.createdAt desc")
	List<WorkRequest> search(@Param("organizationId") Long organizationId, @Param("staffId") Long staffId,
			@Param("status") WorkRequestStatus status, @Param("title") String title);

	@Query("select distinct request from WorkRequest request left join WorkRequestStaff assignment "
			+ "on assignment.workRequest = request "
			+ "where (:organizationId is null or request.organization.id = :organizationId) "
			+ "and (:staffId is null or assignment.staff.id = :staffId) "
			+ "and (:status is null or request.status = :status) "
			+ "and (:keyword is null or lower(request.requestCode) like lower(concat('%', :keyword, '%')) "
			+ "or lower(request.title) like lower(concat('%', :keyword, '%')) "
			+ "or lower(request.description) like lower(concat('%', :keyword, '%'))) "
			+ "and (:projectName is null or lower(coalesce(request.projectName, request.title, '')) like lower(concat('%', :projectName, '%'))) "
			+ "and (:assigneeId is null or request.assigneeName = (select staff.fullName from User staff where staff.id = :assigneeId) "
			+ "or (:assigneeId is null or assignment.staff.id = :assigneeId)) "
			+ "and (:startDate is null or request.enteredAt >= :startDate) "
			+ "and (:endDate is null or request.enteredAt < :endDate) "
			+ "order by request.createdAt desc")
	List<WorkRequest> searchFiltered(@Param("organizationId") Long organizationId,
			@Param("staffId") Long staffId, @Param("status") WorkRequestStatus status,
			@Param("keyword") String keyword, @Param("startDate") LocalDate startDate,
			@Param("endDate") LocalDate endDate, @Param("assigneeId") Long assigneeId,
			@Param("projectName") String projectName);

	@Query("select distinct request from WorkRequest request join WorkRequestStaff assignment "
			+ "on assignment.workRequest = request where assignment.staff.id = :staffId order by request.createdAt desc")
	List<WorkRequest> findAssignedToStaff(@Param("staffId") Long staffId);
}