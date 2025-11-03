package com.bookexchange.user.service;

import org.springframework.web.multipart.MultipartFile;

public interface AvatarStorageService {
    /** Stores the avatar file and returns the relative path (e.g. "avatars/<id>.png"). */
    String storeAvatar(String userId, MultipartFile file);
}
