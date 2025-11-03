package com.bookx.messaging.dto;

import java.time.Instant;

public record MessageResponse(
        String id,
        String threadId,
        String senderUserId,
        String content,
        Instant createdAt
) {}
