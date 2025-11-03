package com.bookexchange.user.service;

import com.bookexchange.user.dto.CreateUserProfileRequest;
import com.bookexchange.user.dto.UpdateUserProfileRequest;
import com.bookexchange.user.dto.UserProfileResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserProfileService {
    UserProfileResponse create(String keycloakSub, CreateUserProfileRequest req);
    UserProfileResponse getMine(String keycloakSub);
    UserProfileResponse getById(String id);
    UserProfileResponse updateMine(String keycloakSub, UpdateUserProfileRequest req);
    UserProfileResponse updateMyAvatar(String keycloakSub, String avatarRelativePath);
    Page<UserProfileResponse> search(String q, Pageable pageable);
}
