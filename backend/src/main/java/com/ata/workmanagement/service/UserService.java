package com.ata.workmanagement.service;

import com.ata.workmanagement.common.enums.AccountStatus;
import com.ata.workmanagement.common.enums.OrganizationType;
import com.ata.workmanagement.common.exception.BusinessException;
import com.ata.workmanagement.common.exception.ResourceNotFoundException;
import com.ata.workmanagement.entity.Organization;
import com.ata.workmanagement.repository.OrganizationRepository;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.repository.RoleRepository;
import com.ata.workmanagement.entity.StaffCategory;
import com.ata.workmanagement.repository.StaffCategoryRepository;
import com.ata.workmanagement.dto.CreateUserRequest;
import com.ata.workmanagement.dto.ChangePasswordRequest;
import com.ata.workmanagement.dto.UpdateUserRequest;
import com.ata.workmanagement.dto.UserResponse;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.mapper.UserMapper;
import com.ata.workmanagement.repository.UserRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final OrganizationRepository organizationRepository;
	private final RoleRepository roleRepository;
	private final StaffCategoryRepository staffCategoryRepository;
	private final PasswordEncoder passwordEncoder;
	private final UserMapper userMapper;

	@Transactional
	public void changePassword(String email, ChangePasswordRequest request) {
		User user = userRepository.findByEmailIgnoreCase(email)
				.or(() -> userRepository.findByUsernameIgnoreCase(email))
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
			throw new BusinessException("現在のパスワードが正しくありません");
		}
		if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
			throw new BusinessException("新しいパスワードは現在のパスワードと異なる必要があります");
		}
		user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
		userRepository.save(user);
	}

	@Transactional(readOnly = true)
	public List<UserResponse> list() {
		return userRepository.findAll(Sort.by(Sort.Direction.ASC, "fullName")).stream()
				.map(userMapper::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public UserResponse getById(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		return userMapper.toResponse(user);
	}

	@Transactional(readOnly = true)
	public List<UserResponse> listStaff() {
		return userRepository.findAll(Sort.by(Sort.Direction.ASC, "fullName")).stream()
				.filter(user -> hasRole(user, "STAFF")).map(userMapper::toResponse).toList();
	}

	@Transactional
	public UserResponse create(CreateUserRequest request) {
		String email = normalizeEmail(request.email());
		if (userRepository.existsByEmailIgnoreCase(email)) {
			throw new BusinessException("Email address is already registered", HttpStatus.CONFLICT);
		}
		String username = normalizeUsername(request.username(), email);
		if (userRepository.existsByUsernameIgnoreCase(username)) {
			throw new BusinessException("Username is already registered", HttpStatus.CONFLICT);
		}
		Organization organization = request.organizationId() == null ? null : organizationRepository.findById(request.organizationId())
				.orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
		Set<Role> roles = resolveRoles(request.roles());
		Set<StaffCategory> categories = resolveCategories(request.staffCategoryCodes());
		validateOrganizationRoles(organization, roles, categories);
		User user = User.builder().fullName(request.fullName().trim()).email(email).username(username)
				.passwordHash(passwordEncoder.encode(request.password())).organization(organization)
				.accountStatus(AccountStatus.ACTIVE).roles(roles).staffCategories(categories).build();
		return userMapper.toResponse(userRepository.save(user));
	}

	@Transactional
	public UserResponse update(Long userId, UpdateUserRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		if (request.fullName() != null) {
			user.setFullName(request.fullName().trim());
		}
		if (request.accountStatus() != null) {
			user.setAccountStatus(request.accountStatus());
		}
		if (request.email() != null) {
			String email = normalizeEmail(request.email());
			if (!email.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmailIgnoreCase(email)) {
				throw new BusinessException("Email address is already registered", HttpStatus.CONFLICT);
			}
			user.setEmail(email);
		}
		if (request.username() != null) {
			String username = normalizeUsername(request.username(), user.getEmail());
			if (!username.equalsIgnoreCase(user.getUsername()) && userRepository.existsByUsernameIgnoreCase(username)) {
				throw new BusinessException("Username is already registered", HttpStatus.CONFLICT);
			}
			user.setUsername(username);
		}
		if (request.newPassword() != null) {
			user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
		}
		Organization organization = user.getOrganization();
		if (request.organizationId() != null) {
			organization = organizationRepository.findById(request.organizationId())
					.orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
		}
		Set<Role> roles = request.roles() == null ? user.getRoles() : resolveRoles(request.roles());
		Set<StaffCategory> categories = request.staffCategoryCodes() == null
				? user.getStaffCategories() : resolveCategories(request.staffCategoryCodes());
		if (request.roles() != null || request.staffCategoryCodes() != null || request.organizationId() != null) {
			validateOrganizationRoles(organization, roles, categories);
			user.setOrganization(organization);
			user.setRoles(roles);
			user.setStaffCategories(categories);
		}
		return userMapper.toResponse(userRepository.save(user));
	}

	@Transactional
	public void softDelete(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		boolean privileged = hasRole(user, "ADMIN");
		if (privileged) {
			long privilegedCount = userRepository.findAllByRoles_Name("ADMIN").stream()
					.filter(candidate -> candidate.getDeletedAt() == null)
					.count()
					;
			if (privilegedCount <= 1) {
				throw new BusinessException("The final administrator cannot be deleted");
			}
		}
		user.setDeletedAt(java.time.Instant.now());
		user.setAccountStatus(AccountStatus.DELETED);
		userRepository.save(user);
	}

	private Set<Role> resolveRoles(Set<String> names) {
		if (names == null || names.isEmpty()) {
			throw new BusinessException("At least one role must be assigned");
		}
		return names.stream().map(name -> roleRepository.findByName(normalizeCode(name))
				.orElseThrow(() -> new BusinessException("Unknown role: " + name)))
				.collect(Collectors.toSet());
	}

	private Set<StaffCategory> resolveCategories(Set<String> codes) {
		if (codes == null || codes.isEmpty()) {
			return new HashSet<>();
		}
		return codes.stream().map(code -> staffCategoryRepository.findByCategoryCode(normalizeCode(code))
				.orElseThrow(() -> new BusinessException("Unknown staff category: " + code)))
				.collect(Collectors.toSet());
	}

	private void validateOrganizationRoles(Organization organization, Set<Role> roles, Set<StaffCategory> categories) {
		boolean customer = roles.stream().anyMatch(role -> "CUSTOMER".equals(role.getName()));
		boolean staff = roles.stream().anyMatch(role -> "STAFF".equals(role.getName()));
		if ((customer || staff) && organization == null) {
			throw new BusinessException("Customer and staff accounts must belong to an organization");
		}
		if (customer && organization.getOrganizationType() != OrganizationType.CUSTOMER) {
			throw new BusinessException("Customer accounts must belong to customer organizations");
		}
		if (staff && organization.getOrganizationType() != OrganizationType.PROVIDER) {
			throw new BusinessException("Staff accounts must belong to provider organizations");
		}
		if (!staff && !categories.isEmpty()) {
			throw new BusinessException("Staff categories can only be assigned to staff accounts");
		}
	}

	private boolean hasRole(User user, String roleName) {
		return user.getRoles().stream().anyMatch(role -> roleName.equals(role.getName()));
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

	private String normalizeUsername(String username, String email) {
		String candidate = username == null || username.isBlank()
				? email.substring(0, email.indexOf('@') > 0 ? email.indexOf('@') : email.length())
				: username.trim();
		return candidate.toLowerCase(Locale.ROOT);
	}

	private String normalizeCode(String code) {
		return code.trim().toUpperCase(Locale.ROOT);
	}
}