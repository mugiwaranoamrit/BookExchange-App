package com.bookexchange.user.dto;

import jakarta.validation.constraints.*;

public record CreateUserProfileRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 100) String fullName,
        @Pattern(regexp = "^[0-9+()\\-\\s]{0,20}$", message = "invalid phone number")
        String phone,
        @Size(max = 2000) String bio
) {}
