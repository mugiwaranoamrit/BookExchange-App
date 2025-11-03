package com.bookexchange.user.dto;

import com.bookexchange.user.domain.UserProfile;

import java.time.Instant;

public record UserProfileResponse(
        String id,
        String username,
        String email,
        String fullName,
        String phone,
        String bio,
        String avatarUrl,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static UserProfileResponse from(UserProfile u) {
        String avatar = (u.getAvatarPath() == null || u.getAvatarPath().isBlank())
                ? null
                : "/media/" + u.getAvatarPath().replace("\\", "/");

        return new UserProfileResponse(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getPhone(),
                u.getBio(),
                avatar,
                u.isActive(),
                u.getCreatedAt(),
                u.getUpdatedAt()
        );
    }
}
