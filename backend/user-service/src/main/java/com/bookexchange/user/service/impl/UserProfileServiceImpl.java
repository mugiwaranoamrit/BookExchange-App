package com.bookexchange.user.service.impl;

import com.bookexchange.user.domain.UserProfile;
import com.bookexchange.user.dto.CreateUserProfileRequest;
import com.bookexchange.user.dto.UpdateUserProfileRequest;
import com.bookexchange.user.dto.UserProfileResponse;
import com.bookexchange.user.mapper.UserProfileMapper;
import com.bookexchange.user.repository.UserProfileRepository;
import com.bookexchange.user.service.UserProfileService;
import com.bookexchange.user.support.Exceptions.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository repo;
    private final UserProfileMapper mapper;

    @Override
    @Transactional
    public UserProfileResponse create(String sub, CreateUserProfileRequest req) {
        if (repo.existsById(sub)) throw new ConflictException("Profile already exists for this account");
        if (repo.existsByUsernameIgnoreCase(req.username())) throw new ConflictException("Username is taken");
        if (repo.existsByEmailIgnoreCase(req.email())) throw new ConflictException("Email is taken");

        UserProfile entity = UserProfile.builder()
                .id(sub)
                .username(req.username().trim())
                .email(req.email().trim())
                .fullName(req.fullName())
                .phone(req.phone())
                .bio(req.bio())
                .active(true)
                .build();

        entity = repo.save(entity);
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getMine(String sub) {
        UserProfile entity = repo.findById(sub)
                .orElseThrow(() -> new NotFoundException("Profile not found"));
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getById(String id) {
        UserProfile entity = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Profile not found"));
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional
    public UserProfileResponse updateMine(String sub, UpdateUserProfileRequest req) {
        UserProfile entity = repo.findById(sub)
                .orElseThrow(() -> new NotFoundException("Profile not found"));

        String cleanFullName = stripMediaPrefix(req.fullName());
        String cleanPhone    = stripMediaPrefix(req.phone());
        String cleanBio      = stripMediaPrefix(req.bio());

        // If email provided and different (case-insensitive), check uniqueness then set.
        if (req.email() != null && !req.email().isBlank()) {
            String newEmail = stripMediaPrefix(req.email()).trim();
            String currentEmail = entity.getEmail();
            boolean changed = (currentEmail == null) || !currentEmail.equalsIgnoreCase(newEmail);
            if (changed) {
                if (repo.existsByEmailIgnoreCase(newEmail)) {
                    throw new ConflictException("Email is taken");
                }
                entity.setEmail(newEmail);
            }
        }

        // Map the rest (email is ignored in mapper;)
        mapper.updateEntity(entity, new UpdateUserProfileRequest(
                cleanFullName, cleanPhone, cleanBio, null
        ));

        return mapper.toResponse(entity);
    }


    private static String stripMediaPrefix(String s) {
        if (s == null) return null;
        String out = s.trim();
        String lower = out.toLowerCase();
        if (lower.startsWith("/media/")) {
            out = out.substring(7);
        }
        while (out.startsWith("/")) out = out.substring(1);
        return out;
    }

    @Override
    @Transactional
    public UserProfileResponse updateMyAvatar(String sub, String avatarRelativePath) {
        UserProfile entity = repo.findById(sub)
                .orElseThrow(() -> new NotFoundException("Profile not found"));
        entity.setAvatarPath(avatarRelativePath);
        return mapper.toResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserProfileResponse> search(String q, Pageable pageable) {
        String like = (q == null || q.isBlank()) ? "" : q.trim();
        return repo
                .findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(
                        like, like, like, pageable)
                .map(mapper::toResponse);
    }

}
