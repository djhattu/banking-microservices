package com.vision.bank.service;

import com.vision.bank.entity.AppUser;
import com.vision.bank.repository.AppUserRepository;
import java.util.Collections;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
	private final AppUserRepository repo;

	public CustomUserDetailsService(AppUserRepository repo) {
		this.repo = repo;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		AppUser u = repo.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
		return new User(u.getUsername(), u.getPassword(), u.getEnabled(), true, true, true,
				Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + u.getRole())));
	}
}
