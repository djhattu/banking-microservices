package com.vision.bank.service;

import com.vision.bank.dto.AuthResponse;
import com.vision.bank.dto.LoginRequest;
import com.vision.bank.entity.AppUser;
import com.vision.bank.repository.AppUserRepository;
import com.vision.bank.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
	private final CustomUserDetailsService userDetailsService;
	private final AppUserRepository repo;

    public AuthService(AppUserRepository repo,AuthenticationManager authenticationManager,
                       JwtService jwtService, CustomUserDetailsService uds) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.userDetailsService = uds;
        this.repo = repo;
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
    	AppUser u = repo.findByUsername(request.getUsername()).orElseThrow();
		UserDetails userDetails = userDetailsService.loadUserByUsername(u.getUsername());
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token,userDetails.getUsername(),u.getRole());
    }
}
