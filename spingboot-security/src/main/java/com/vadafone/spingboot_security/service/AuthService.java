package com.vadafone.spingboot_security.service;

import com.vadafone.spingboot_security.dto.AuthResponse;
import com.vadafone.spingboot_security.dto.LoginRequest;
import com.vadafone.spingboot_security.dto.ProfileResponse;
import com.vadafone.spingboot_security.dto.RegisterRequest;
import com.vadafone.spingboot_security.entity.AppUser;
import com.vadafone.spingboot_security.entity.Role;
import com.vadafone.spingboot_security.exception.DuplicateResourceException;
import com.vadafone.spingboot_security.repository.AppUserRepository;
import com.vadafone.spingboot_security.security.JwtService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public ProfileResponse register(RegisterRequest req) {
        Role role = req.role() == null ? Role.EMPLOYEE : req.role();
        // Prevent privilege escalation: only a logged-in ADMIN can create another ADMIN
        if (role == Role.ADMIN && !currentUserIsAdmin()) {
            throw new AccessDeniedException("Only an ADMIN can register another ADMIN");
        }
        if (userRepository.existsByUsername(req.username())) {
            throw new DuplicateResourceException("Username already taken: " + req.username());
        }
        if (req.email() != null && userRepository.existsByEmail(req.email())) {
            throw new DuplicateResourceException("Email already registered: " + req.email());
        }
        AppUser user = new AppUser(req.username(), passwordEncoder.encode(req.password()),
                req.fullName(), req.email(), role);
        return ProfileResponse.from(userRepository.save(user));
    }

    public AuthResponse login(LoginRequest req) {
        // Throws BadCredentialsException on wrong username/password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));
        AppUser user = userRepository.findByUsername(req.username()).orElseThrow();
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(),
                user.getUsername(), user.getRole().name());
    }

    private boolean currentUserIsAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
