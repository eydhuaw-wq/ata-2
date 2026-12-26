package com.ata.workmanagement.service;

import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.dto.CreateTimeEntryRequest;
import com.ata.workmanagement.dto.UpdateTimeEntryRequest;
import com.ata.workmanagement.dto.StaffHoursSummaryResponse;
import com.ata.workmanagement.dto.TimeEntryResponse;
import com.ata.workmanagement.entity.TimeEntry;
import com.ata.workmanagement.repository.TimeEntryRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.repository.WorkRequestRepository;
import com.ata.workmanagement.service.WorkRequestService;
import com.ata.workmanagement.mapper.TimeEntryMapper;
import java.util.List;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TimeEntryService {

	private final TimeEntryRepository timeEntryRepository;
	private final UserRepository userRepository;
	private final WorkRequestRepository workRequestRepository;
	private final WorkRequestService workRequestService;
	private final TimeEntryMapper timeEntryMapper;

	@Transactional
	public TimeEntryResponse create(String email, CreateTimeEntryRequest request) {
		User actor = findUser(email);
		requireStaffOrAdmin(actor);
		workRequestService.get(email, request.workRequestId());
		WorkRequest workRequest = workRequestRepository.findById(request.workRequestId())
				.orElseThrow(() -> new ResourceNotFoundException("Work request not found"));
		TimeEntry entry = TimeEntry.builder()
				.workRequest(workRequest).user(actor).workDate(request.workDate())
				.hours(request.hours()).description(request.description()).build();
		return timeEntryMapper.toResponse(timeEntryRepository.save(entry));
	}

	@Transactional(readOnly = true)
	public List<TimeEntryResponse> listForRequest(String email, Long requestId) {
		workRequestService.get(email, requestId);
		return timeEntryRepository.findAllByWorkRequestIdOrderByWorkDateDesc(requestId).stream()
				.map(timeEntryMapper::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public List<StaffHoursSummaryResponse> summarizeByStaffAndMonth(String email, LocalDate requestedMonth) {
		User actor = findUser(email);
		Long userId = null;
		if (hasRole(actor, "STAFF") && !hasRole(actor, "ADMIN")) {
			userId = actor.getId();
		} else if (!hasRole(actor, "ADMIN")) {
			throw new BusinessException("Only staff or administrators can view time summaries", HttpStatus.FORBIDDEN);
		}
		LocalDate from = requestedMonth.withDayOfMonth(1);
		return timeEntryRepository.summarizeHoursByStaff(userId, from, from.plusMonths(1));
	}

	@Transactional
	public TimeEntryResponse update(String email, Long entryId, UpdateTimeEntryRequest request) {
		User actor = findUser(email);
		requireStaffOrAdmin(actor);
		TimeEntry entry = timeEntryRepository.findById(entryId)
				.orElseThrow(() -> new ResourceNotFoundException("Time entry not found"));
		if (!hasRole(actor, "ADMIN") && !actor.getId().equals(entry.getUser().getId())) {
			throw new ResourceNotFoundException("Time entry not found");
		}
		workRequestService.get(email, entry.getWorkRequest().getId());
		if (request.hours() != null) {
			entry.setHours(request.hours());
		}
		if (request.workDate() != null) {
			entry.setWorkDate(request.workDate());
		}
		if (request.description() != null) {
			entry.setDescription(request.description());
		}
		return timeEntryMapper.toResponse(timeEntryRepository.save(entry));
	}

	private User findUser(String email) {
		return userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
	}

	private void requireStaffOrAdmin(User user) {
		if (!hasRole(user, "STAFF") && !hasRole(user, "ADMIN")) {
			throw new BusinessException("Only staff or administrators can record work hours", HttpStatus.FORBIDDEN);
		}
	}

	private boolean hasRole(User user, String roleName) {
		return user.getRoles().stream().anyMatch(role -> roleName.equals(role.getName()));
	}
}