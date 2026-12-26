package com.ata.workmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ata.workmanagement.common.enums.AccountStatus;
import com.ata.workmanagement.common.enums.OrganizationType;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.repository.OrganizationRepository;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.repository.RoleRepository;
import com.ata.workmanagement.repository.StaffCategoryRepository;
import com.ata.workmanagement.dto.CreateUserRequest;
import com.ata.workmanagement.dto.UpdateUserRequest;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.mapper.UserMapperImpl;
import com.ata.workmanagement.repository.UserRepository;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private OrganizationRepository organizationRepository;
	@Mock
	private RoleRepository roleRepository;
	@Mock
	private StaffCategoryRepository staffCategoryRepository;
	@Mock
	private PasswordEncoder passwordEncoder;

	@Test
	void createsUserWithEncodedPasswordAndSafeResponse() {
		Organization organization = Organization.builder().id(5L).organizationType(OrganizationType.CUSTOMER).build();
		Role customerRole = Role.builder().id(2L).name("CUSTOMER").build();
		when(userRepository.existsByEmailIgnoreCase("customer@example.com")).thenReturn(false);
		when(organizationRepository.findById(5L)).thenReturn(Optional.of(organization));
		when(roleRepository.findByName("CUSTOMER")).thenReturn(Optional.of(customerRole));
		when(passwordEncoder.encode("safe-password-123")).thenReturn("$2a$encoded-value");
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
			User user = invocation.getArgument(0);
			user.setId(8L);
			return user;
		});
		UserService service = new UserService(userRepository, organizationRepository, roleRepository,
				staffCategoryRepository, passwordEncoder, new UserMapperImpl());

		var response = service.create(new CreateUserRequest("Customer User", " CUSTOMER@example.com ",
				"safe-password-123", 5L, Set.of("customer"), Set.of()));

		assertEquals("customer@example.com", response.email());
		assertEquals(Set.of("CUSTOMER"), response.roles());
		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(userCaptor.capture());
		assertEquals("$2a$encoded-value", userCaptor.getValue().getPasswordHash());
	}

	@Test
	void updatesUserOrganizationWhenRoleMatchesOrganizationType() {
		Organization oldOrganization = Organization.builder().id(5L)
				.organizationType(OrganizationType.CUSTOMER).build();
		Organization newOrganization = Organization.builder().id(6L)
				.organizationType(OrganizationType.CUSTOMER).build();
		Role customerRole = Role.builder().id(2L).name("CUSTOMER").build();
		User user = User.builder().id(8L).organization(oldOrganization).fullName("Customer User")
				.email("customer@example.com").accountStatus(AccountStatus.ACTIVE)
				.roles(Set.of(customerRole)).staffCategories(Set.of()).build();
		when(userRepository.findById(8L)).thenReturn(Optional.of(user));
		when(organizationRepository.findById(6L)).thenReturn(Optional.of(newOrganization));
		when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
		UserService service = new UserService(userRepository, organizationRepository, roleRepository,
				staffCategoryRepository, passwordEncoder, new UserMapperImpl());

		var response = service.update(8L, new UpdateUserRequest(null, null, null, null, null, null, 6L));

		assertEquals(6L, response.organizationId());
		verify(userRepository).save(user);
	}
}