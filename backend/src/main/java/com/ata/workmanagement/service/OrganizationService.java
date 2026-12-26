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

@Service
@RequiredArgsConstructor
public class OrganizationService {

	private final OrganizationRepository organizationRepository;
	private final OrganizationMapper organizationMapper;

	@Transactional
	public OrganizationResponse create(CreateOrganizationRequest request) {
		Organization organization = Organization.builder()
				.name(request.name().trim()).organizationType(request.organizationType())
				.departmentContact(request.departmentContact()).email(request.email())
				.phone(request.phone()).address(request.address()).build();
		return organizationMapper.toResponse(organizationRepository.save(organization));
	}

	@Transactional(readOnly = true)
	public List<OrganizationResponse> list() {
		return organizationRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
				.map(organizationMapper::toResponse).toList();
	}
}