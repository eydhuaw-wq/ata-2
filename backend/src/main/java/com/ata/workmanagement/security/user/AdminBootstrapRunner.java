package com.ata.workmanagement.security.user;

import com.ata.workmanagement.common.enums.AccountStatus;
import com.ata.workmanagement.entity.Role;
import com.ata.workmanagement.repository.RoleRepository;
import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminBootstrapRunner implements ApplicationRunner {

	private final String email;
	private final String password;
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	public AdminBootstrapRunner(@Value("${BOOTSTRAP_ADMIN_EMAIL:}") String email,
			@Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String password, UserRepository userRepository,
			RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
		this.email = email;
		this.password = password;
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(ApplicationArguments arguments) {
		if (email.isBlank() && password.isBlank()) {
			return;
		}
		if (email.isBlank() || password.isBlank()) {
			throw new IllegalStateException("Set both BOOTSTRAP_ADMIN_EMAIL and BOOTSTRAP_ADMIN_PASSWORD, or neither");
		}
		if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new IllegalStateException("Bootstrap admin password must be at least 12 characters and at most 72 UTF-8 bytes");
		}
		String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
		Optional<User> existingUser = userRepository.findByEmailIgnoreCase(normalizedEmail);
		if (existingUser.isPresent()) {
			boolean alreadyAdmin = existingUser.get().getRoles().stream().anyMatch(role -> "ADMIN".equals(role.getName()));
			if (alreadyAdmin) {
				return;
			}
			throw new IllegalStateException("Bootstrap admin email is already used by a non-admin account");
		}
		Role adminRole = roleRepository.findByName("ADMIN")
				.orElseThrow(() -> new IllegalStateException("ADMIN role was not seeded by the database migration"));
		User admin = User.builder().fullName("System Administrator").email(normalizedEmail)
				.passwordHash(passwordEncoder.encode(password)).accountStatus(AccountStatus.ACTIVE)
				.roles(Set.of(adminRole)).build();
		userRepository.save(admin);
	}
}