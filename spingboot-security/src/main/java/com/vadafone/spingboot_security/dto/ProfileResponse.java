package com.vadafone.spingboot_security.dto;

import com.vadafone.spingboot_security.entity.AppUser;

public record ProfileResponse(Long id, String username, String fullName, String email, String phone, String role) {

    public static ProfileResponse from(AppUser u) {
        return new ProfileResponse(u.getId(), u.getUsername(), u.getFullName(), u.getEmail(),
                u.getPhone(), u.getRole().name());
    }
}
