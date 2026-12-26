package com.ata.workmanagement.service;

import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import com.ata.workmanagement.dto.CreateWorkEstimateRequest;
import com.ata.workmanagement.dto.WorkEstimateResponse;
import com.ata.workmanagement.entity.WorkEstimate;
import com.ata.workmanagement.entity.WorkRequest;
import com.ata.workmanagement.mapper.WorkEstimateMapper;
import com.ata.workmanagement.repository.WorkEstimateRepository;
import com.ata.workmanagement.repository.WorkRequestRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkEstimateService {

	private final WorkEstimateRepository estimateRepository;
	private final WorkRequestRepository workRequestRepository;
	private final UserRepository userRepository;
	private final WorkEstimateMapper workEstimateMapper;

	@Transactional
	public WorkEstimateResponse create(String email, Long requestId, CreateWorkEstimateRequest request) {
		User admin = requireAdmin(email);
		WorkRequest workRequest = workRequestRepository.findById(requestId)
				.orElseThrow(() -> new ResourceNotFoundException("Work request not found"));
		WorkEstimate estimate = estimateRepository.save(WorkEstimate.builder().workRequest(workRequest)
				.estimatedBy(admin).estimatedHours(request.estimatedHours()).notes(request.notes()).build());
		workRequest.setEstimatedHours(request.estimatedHours());
		workRequestRepository.save(workRequest);
		return workEstimateMapper.toResponse(estimate);
	}

	@Transactional(readOnly = true)
	public List<WorkEstimateResponse> list(String email, Long requestId) {
		requireAdmin(email);
		if (!workRequestRepository.existsById(requestId)) {
			throw new ResourceNotFoundException("Work request not found");
		}
		return estimateRepository.findAllByWorkRequestIdOrderByCreatedAtDesc(requestId).stream()
				.map(workEstimateMapper::toResponse).toList();
	}

	private User requireAdmin(String email) {
		User user = userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		if (user.getRoles().stream().noneMatch(role -> "ADMIN".equals(role.getName()))) {
			throw new BusinessException("Administrator access is required", HttpStatus.FORBIDDEN);
		}
		return user;
	}
}