package com.ata.workmanagement.mapper;

import com.ata.workmanagement.dto.UserResponse;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.entity.StaffCategory;
import com.ata.workmanagement.entity.User;
import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {

	@Mapping(target = "organizationId", source = "organization.id")
	@Mapping(target = "roles", source = "roles", qualifiedByName = "roleNames")
	@Mapping(target = "staffCategoryCodes", source = "staffCategories", qualifiedByName = "staffCategoryCodes")
	UserResponse toResponse(User user);

	@Named("roleNames")
	default Set<String> roleNames(Set<Role> roles) {
		return roles == null ? Set.of() : roles.stream().map(Role::getName).collect(Collectors.toUnmodifiableSet());
	}

	@Named("staffCategoryCodes")
	default Set<String> staffCategoryCodes(Set<StaffCategory> categories) {
		return categories == null ? Set.of()
				: categories.stream().map(StaffCategory::getCategoryCode).collect(Collectors.toUnmodifiableSet());
	}
}