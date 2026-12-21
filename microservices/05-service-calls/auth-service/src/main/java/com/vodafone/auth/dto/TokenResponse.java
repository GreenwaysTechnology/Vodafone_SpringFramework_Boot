package com.vodafone.auth.dto;

public record TokenResponse(String token, String tokenType, long expiresInSeconds, String role) {
}
