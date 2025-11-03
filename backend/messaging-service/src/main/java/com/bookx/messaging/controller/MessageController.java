package com.bookx.messaging.controller;

import com.bookx.messaging.dto.MessageResponse;
import com.bookx.messaging.dto.PageResponse;
import com.bookx.messaging.dto.SendMessageRequest;
import com.bookx.messaging.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/threads/{threadId}/messages")
public class MessageController {
    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<PageResponse<MessageResponse>> list(
            @PathVariable("threadId") String threadId,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "50") int size) {
        var p = service.list(threadId, page, size);
        return ResponseEntity.ok(new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages()));
    }

    @PostMapping
    public ResponseEntity<MessageResponse> send(@PathVariable("threadId") String threadId,
                                                @Valid @RequestBody SendMessageRequest req) {
        return ResponseEntity.ok(service.send(threadId, req));
    }
}
