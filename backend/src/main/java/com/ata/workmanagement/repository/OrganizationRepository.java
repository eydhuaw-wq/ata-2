package com.ata.workmanagement.repository;

import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.common.enums.OrganizationType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

	Optional<Organization> findFirstByNameAndOrganizationType(String name, OrganizationType organizationType);
}