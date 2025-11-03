package com.bookexchange.user.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class PublicController {

    @GetMapping("/users/public/ping")
    public Map<String, String> ping() {
        return Map.of("message", "user-service: pong");
    }
}
