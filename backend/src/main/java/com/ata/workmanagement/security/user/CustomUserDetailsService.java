package com.ata.workmanagement.security.user;

import com.ata.workmanagement.entity.User;
import com.ata.workmanagement.repository.UserRepository;
import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user = userRepository.findByUsernameIgnoreCase(username)
				.orElseGet(() -> userRepository.findByEmailIgnoreCase(username).orElse(null));
		if (user == null) throw new UsernameNotFoundException("Invalid username or password");
		if (user.getOrganization() != null && !user.getOrganization().isActive()) {
			throw new UsernameNotFoundException("Organization is inactive");
		}
		Long organizationId = user.getOrganization() == null ? null : user.getOrganization().getId();
		List<String> roles = user.getRoles().stream().map(role -> role.getName()).toList();
		return new CustomUserDetails(user.getId(), organizationId, user.getEmail(), user.getUsername(), user.getPasswordHash(),
				user.getAccountStatus(), roles);
	}
}