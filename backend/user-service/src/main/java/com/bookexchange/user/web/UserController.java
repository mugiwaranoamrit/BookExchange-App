package com.bookexchange.user.web;

import com.bookexchange.user.dto.CreateUserProfileRequest;
import com.bookexchange.user.dto.UpdateUserProfileRequest;
import com.bookexchange.user.dto.UserProfileResponse;
import com.bookexchange.user.service.AvatarStorageService;
import com.bookexchange.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService service;
    private final AvatarStorageService avatarStorage;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public UserProfileResponse create(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody CreateUserProfileRequest req) {
        return service.create(jwt.getSubject(), req);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public UserProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return service.getMine(jwt.getSubject());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public UserProfileResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody UpdateUserProfileRequest req) {
        return service.updateMine(jwt.getSubject(), req);
    }

    @PostMapping(path = "/me/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('USER')")
    public UserProfileResponse uploadAvatar(@AuthenticationPrincipal Jwt jwt,
                                            @RequestPart("file") MultipartFile file) {
        String rel = avatarStorage.storeAvatar(jwt.getSubject(), file);
        return service.updateMyAvatar(jwt.getSubject(), rel);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public UserProfileResponse getById(@PathVariable("id") String id) {
        return service.getById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Page<UserProfileResponse> search(
            @RequestParam(value = "q", required = false) String q,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "20") int size,
            @RequestParam(value = "sort", defaultValue = "createdAt,desc") String sort) {

        String[] s = sort.split(",", 2);
        Sort.Direction dir = (s.length == 2 && "asc".equalsIgnoreCase(s[1])) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort by = Sort.by(dir, s[0]);
        return service.search(q, PageRequest.of(page, Math.min(size, 100), by));
    }

    @GetMapping("/secure/ping")
    @PreAuthorize("hasRole('USER')")
    public Map<String, Object> securePing(@AuthenticationPrincipal Jwt jwt) {
        return Map.of("message","secure pong", "sub", jwt.getSubject(),
                "username", jwt.getClaimAsString("preferred_username"));
    }
}
