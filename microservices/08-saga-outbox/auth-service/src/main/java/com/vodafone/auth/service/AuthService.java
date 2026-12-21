package com.vodafone.auth.service;

import com.vodafone.auth.dto.LoginRequest;
import com.vodafone.auth.dto.RegisterRequest;
import com.vodafone.auth.dto.TokenResponse;
import com.vodafone.auth.dto.UserResponse;
import com.vodafone.auth.entity.AppUser;
import com.vodafone.auth.entity.Role;
import com.vodafone.auth.exception.DuplicateResourceException;
import com.vodafone.auth.exception.InvalidCredentialsException;
import com.vodafone.auth.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

@Service
public class AuthService {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final Duration tokenLifetime;

    public AuthService(AppUserRepository repository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder,
                       @Value("${ems.jwt.lifetime}") Duration tokenLifetime) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.tokenLifetime = tokenLifetime;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (repository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username already taken: " + request.username());
        }
        AppUser user = new AppUser(request.username(), passwordEncoder.encode(request.password()), Role.EMPLOYEE);
        return UserResponse.from(repository.save(user));
    }

    public TokenResponse login(LoginRequest request) {
        AppUser user = repository.findByUsername(request.username())
                .filter(u -> passwordEncoder.matches(request.password(), u.getPasswordHash()))
                .orElseThrow(InvalidCredentialsException::new);

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("auth-service")
                .subject(user.getUsername())
                .claim("role", user.getRole().name())
                .issuedAt(now)
                .expiresAt(now.plus(tokenLifetime))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", tokenLifetime.toSeconds(), user.getRole().name());
    }
}
