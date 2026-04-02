package com.vision.bank.controller;

import com.vision.bank.dto.AuthResponse;
import com.vision.bank.dto.LoginRequest;
import com.vision.bank.service.AuthService;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	private static final Logger logger = LoggerFactory.getLogger(AuthController.class);


    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    	logger.info("login received for: userName={}",
                request.getUsername());
        return authService.login(request);
    }
}