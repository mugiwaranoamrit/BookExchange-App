package com.bookexchange.user.web.advice;

import com.bookexchange.user.repository.UserProfileRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/internal/users")
public class UserLookupController {

    private UserProfileRepository repo ; // Whatever you already use for /users/me

    // GET /users/basic?ids=a&ids=b&ids=c
    @GetMapping("/basic")
    public List<Map<String, String>> basic(@RequestParam List<String> ids) {
        return repo.findAllById(ids).stream()
                .map(u -> Map.of("id", u.getId(), "username", u.getUsername()))
                .toList();
    }
}
