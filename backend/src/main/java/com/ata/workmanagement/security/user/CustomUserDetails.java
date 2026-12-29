package com.ata.workmanagement.security.user;

import com.ata.workmanagement.common.enums.AccountStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class CustomUserDetails implements UserDetails {

	private final Long id;
	private final Long organizationId;
	private final String email;
	private final String username;
	private final String passwordHash;
	private final AccountStatus accountStatus;
	private final List<GrantedAuthority> authorities;

	public CustomUserDetails(Long id, Long organizationId, String email, String username, String passwordHash,
			AccountStatus accountStatus, List<String> roles) {
		this.id = id;
		this.organizationId = organizationId;
		this.email = email;
		this.username = username;
		this.passwordHash = passwordHash;
		this.accountStatus = accountStatus;
		this.authorities = roles.stream()
				.map(role -> new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role))
				.map(GrantedAuthority.class::cast)
				.toList();
	}

	public Long getId() {
		return id;
	}

	public Long getOrganizationId() {
		return organizationId;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return authorities;
	}

	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return accountStatus != AccountStatus.LOCKED;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	@Override
	public boolean isEnabled() {
		return accountStatus == AccountStatus.ACTIVE;
	}
}