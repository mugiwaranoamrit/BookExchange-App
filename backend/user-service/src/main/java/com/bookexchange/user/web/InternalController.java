package com.bookexchange.user.web;

import com.bookexchange.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/users/internal")
@RequiredArgsConstructor
public class InternalController {
    private final UserProfileRepository repo;

    @GetMapping("/{id}/active")
    public Map<String, Boolean> isActive(@PathVariable String id) {
        var u = repo.findById(id).orElse(null);
        return Map.of("active", u != null && Boolean.TRUE.equals(u.isActive()));
    }
}
