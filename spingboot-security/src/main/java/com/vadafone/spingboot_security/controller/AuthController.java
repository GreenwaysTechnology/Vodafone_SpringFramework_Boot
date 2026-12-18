package com.vadafone.spingboot_security.controller;

import com.vadafone.spingboot_security.dto.AuthResponse;
import com.vadafone.spingboot_security.dto.LoginRequest;
import com.vadafone.spingboot_security.dto.ProfileResponse;
import com.vadafone.spingboot_security.dto.RegisterRequest;
import com.vadafone.spingboot_security.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Register a user in PostgreSQL. Public; ADMIN role requires an ADMIN token. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ProfileResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /** Login for both ADMIN and EMPLOYEE. Returns a JWT. */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
