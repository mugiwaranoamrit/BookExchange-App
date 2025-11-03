package com.bookexchange.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserProfileRequest(
        @Size(max = 100) String fullName,
        @Pattern(regexp = "^[0-9+()\\-\\s]{0,20}$", message = "invalid phone number")
        String phone,
        @Size(max = 2000) String bio,
        @Email @Size(max = 255) String email   // NEW: editable profile email (not Keycloak account email)
) {}
