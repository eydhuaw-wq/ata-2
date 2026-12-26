package com.ata.workmanagement.controller;

import com.ata.workmanagement.common.response.ApiResponse;
import com.ata.workmanagement.dto.WorkListOptionRequest;
import com.ata.workmanagement.dto.WorkListOptionResponse;
import com.ata.workmanagement.entity.WorkListOption;
import com.ata.workmanagement.repository.WorkListOptionRepository;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/work-list-options")
@RequiredArgsConstructor
public class WorkListOptionController {
	private final WorkListOptionRepository repository;

	@GetMapping
	public ApiResponse<List<WorkListOptionResponse>> list(@RequestParam String type,
			@RequestParam(defaultValue = "true") boolean activeOnly) {
		String optionType = normalizeType(type);
		List<WorkListOption> options = activeOnly
				? repository.findAllByOptionTypeAndActiveTrueOrderByCodeAsc(optionType)
				: repository.findAllByOptionTypeOrderByCodeAsc(optionType);
		return ApiResponse.success("Work list options retrieved successfully",
				options.stream().map(this::toResponse).toList());
	}

	@PostMapping
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN') or hasRole('STAFF')")
	public ApiResponse<WorkListOptionResponse> create(@RequestParam String type,
			@Valid @RequestBody WorkListOptionRequest request) {
		String optionType = normalizeType(type);
		String code = request.code().trim().toUpperCase();
		if (repository.findByOptionTypeAndCode(optionType, code).isPresent()) {
			throw new BusinessException("Mã lựa chọn đã tồn tại", HttpStatus.CONFLICT);
		}
		WorkListOption option = repository.save(WorkListOption.builder()
				.optionType(optionType).code(code)
				.name(request.name() == null || request.name().isBlank() ? code : request.name().trim())
				.active(request.active() == null || request.active()).build());
		return ApiResponse.success("Work list option created successfully", toResponse(option));
	}

	@PatchMapping("/{optionId}")
	@PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN') or hasRole('STAFF')")
	public ApiResponse<WorkListOptionResponse> update(@PathVariable Long optionId,
			@Valid @RequestBody WorkListOptionRequest request) {
		WorkListOption option = repository.findById(optionId)
				.orElseThrow(() -> new ResourceNotFoundException("Work list option not found"));
		if (request.name() != null) option.setName(request.name().trim());
		if (request.active() != null) option.setActive(request.active());
		if (request.code() != null && !request.code().isBlank()) {
			String code = request.code().trim().toUpperCase();
			if (!code.equals(option.getCode())
					&& repository.findByOptionTypeAndCode(option.getOptionType(), code).isPresent()) {
				throw new BusinessException("Mã lựa chọn đã tồn tại", HttpStatus.CONFLICT);
			}
			option.setCode(code);
		}
		return ApiResponse.success("Work list option updated successfully", toResponse(repository.save(option)));
	}

	private String normalizeType(String type) {
		String optionType = type == null ? "" : type.trim().toUpperCase();
		if (!"OP".equals(optionType) && !"JP".equals(optionType)) {
			throw new BusinessException("Loại danh mục phải là OP hoặc JP", HttpStatus.BAD_REQUEST);
		}
		return optionType;
	}

	private WorkListOptionResponse toResponse(WorkListOption option) {
		return new WorkListOptionResponse(option.getId(), option.getOptionType(), option.getCode(),
				option.getName(), option.getActive());
	}
}
