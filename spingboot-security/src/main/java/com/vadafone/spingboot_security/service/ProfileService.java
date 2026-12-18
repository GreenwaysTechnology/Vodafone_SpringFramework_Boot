package com.vadafone.spingboot_security.service;

import com.vadafone.spingboot_security.dto.ProfileResponse;
import com.vadafone.spingboot_security.dto.ProfileUpdateRequest;
import com.vadafone.spingboot_security.entity.AppUser;
import com.vadafone.spingboot_security.exception.DuplicateResourceException;
import com.vadafone.spingboot_security.exception.ResourceNotFoundException;
import com.vadafone.spingboot_security.repository.AppUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Every user (ADMIN or EMPLOYEE) can view and update only their own profile. */
@Service
@Transactional(readOnly = true)
public class ProfileService {

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public ProfileService(AppUserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public ProfileResponse getProfile(String username) {
        return ProfileResponse.from(get(username));
    }

    @Transactional
    public ProfileResponse updateProfile(String username, ProfileUpdateRequest req) {
        AppUser user = get(username);
        if (req.email() != null) {
            if (repository.existsByEmailAndIdNot(req.email(), user.getId())) {
                throw new DuplicateResourceException("Email already registered: " + req.email());
            }
            user.setEmail(req.email());
        }
        if (req.fullName() != null) user.setFullName(req.fullName());
        if (req.phone() != null) user.setPhone(req.phone());
        if (req.password() != null) user.setPassword(passwordEncoder.encode(req.password()));
        return ProfileResponse.from(user);
    }

    private AppUser get(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }
}
