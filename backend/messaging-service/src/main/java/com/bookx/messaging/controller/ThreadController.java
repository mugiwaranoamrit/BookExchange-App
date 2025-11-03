package com.bookx.messaging.controller;

import com.bookx.messaging.dto.*;
import com.bookx.messaging.service.ThreadService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/threads")
public class ThreadController {

    private final ThreadService service;

    public ThreadController(ThreadService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ThreadResponse> create(@Valid @RequestBody CreateThreadRequest req) {
        return ResponseEntity.ok(service.createOrGet(req));
    }

    @GetMapping
    public ResponseEntity<PageResponse<ThreadSummaryResponse>> list(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        return ResponseEntity.ok(service.listMyThreads(page, size));
    }

    @GetMapping("/{threadId}")
    public ResponseEntity<ThreadResponse> get(@PathVariable("threadId") String threadId) {
        return ResponseEntity.ok(service.get(threadId));
    }

    @PostMapping("/{threadId}/read")
    public ResponseEntity<Void> markRead(@PathVariable("threadId") String threadId,
                                         @RequestBody(required = false) MarkReadRequest req) {
        service.markRead(threadId, req == null ? null : req.upToTime());
        return ResponseEntity.noContent().build();
    }
}
