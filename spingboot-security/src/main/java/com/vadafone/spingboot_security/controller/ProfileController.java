package com.vadafone.spingboot_security.controller;

import com.vadafone.spingboot_security.dto.ProfileResponse;
import com.vadafone.spingboot_security.dto.ProfileUpdateRequest;
import com.vadafone.spingboot_security.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/** Update profile: ADMIN + EMPLOYEE (each user edits only their own profile). */
@RestController
@RequestMapping("/api/profile")
@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    public ProfileResponse myProfile(Authentication authentication) {
        return profileService.getProfile(authentication.getName());
    }

    @PutMapping
    public ProfileResponse updateProfile(Authentication authentication,
                                         @Valid @RequestBody ProfileUpdateRequest request) {
        return profileService.updateProfile(authentication.getName(), request);
    }
}
