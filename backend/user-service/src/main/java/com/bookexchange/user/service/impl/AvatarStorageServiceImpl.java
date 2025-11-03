package com.bookexchange.user.service.impl;

import com.bookexchange.user.service.AvatarStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

@Service
@RequiredArgsConstructor
public class AvatarStorageServiceImpl implements AvatarStorageService {

    @Value("${app.media.root:${user.home}/book-exchange/uploads}")
    private String mediaRoot;

    @Value("${app.media.avatars-subdir:avatars}")
    private String avatarsDir;

    @Override
    public String storeAvatar(String userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Empty file");
        }
        String contentType = file.getContentType() == null ? "" : file.getContentType();
        if (!MediaType.IMAGE_JPEG_VALUE.equals(contentType) &&
                !MediaType.IMAGE_PNG_VALUE.equals(contentType)) {
            throw new IllegalArgumentException("Only PNG or JPEG avatars are allowed");
        }

        String ext = MediaType.IMAGE_PNG_VALUE.equals(contentType) ? ".png" : ".jpg";
        String filename = userId + ext;

        try {
            Path root = Paths.get(mediaRoot).toAbsolutePath().normalize();
            Path dir = root.resolve(avatarsDir);
            Files.createDirectories(dir);

            Path target = dir.resolve(filename).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String rel = Path.of(avatarsDir).resolve(filename).toString();
            return rel.replace("\\", "/");
        } catch (IOException e) {
            throw new RuntimeException("Failed to store avatar", e);
        }
    }
}
