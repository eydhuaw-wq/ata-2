package com.ata.workmanagement.service;

import com.ata.workmanagement.dto.CreateOrganizationRequest;
import com.ata.workmanagement.dto.OrganizationResponse;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.mapper.OrganizationMapper;
import com.ata.workmanagement.repository.OrganizationRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OrganizationService {

	private final OrganizationRepository organizationRepository;
	private final OrganizationMapper organizationMapper;

	@Transactional
	public OrganizationResponse create(CreateOrganizationRequest request) {
		Organization organization = Organization.builder()
				.name(request.name().trim()).companyCode(normalizeCode(request.companyCode()))
				.organizationType(request.organizationType())
				.departmentContact(request.departmentContact()).email(request.email())
				.phone(request.phone()).address(request.address()).build();
		return organizationMapper.toResponse(organizationRepository.save(organization));
	}

	@Transactional(readOnly = true)
	public List<OrganizationResponse> list() {
		return organizationRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
				.filter(organization -> organization.getDeletedAt() == null)
				.map(organizationMapper::toResponse).toList();
	}

	@Transactional
	public OrganizationResponse setActive(Long id, boolean active) {
		Organization organization = organizationRepository.findById(id)
				.orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
						org.springframework.http.HttpStatus.NOT_FOUND));
		organization.setActive(active);
		return organizationMapper.toResponse(organizationRepository.save(organization));
	}

	@Transactional
	public void softDelete(Long id) {
		Organization organization = organizationRepository.findById(id)
				.orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
						org.springframework.http.HttpStatus.NOT_FOUND));
		organization.setDeletedAt(Instant.now());
		organization.setActive(false);
		organizationRepository.save(organization);
	}

	private String normalizeCode(String code) {
		return code == null || code.isBlank() ? null : code.trim().toUpperCase();
	}
}