package com.bookx.messaging.dto;

import java.time.Instant;
import java.util.List;

public record ThreadSummaryResponse(
        String threadId,
        String exchangeId,
        List<String> participants,
        String lastMessageSnippet,
        Instant lastMessageAt,
        long unreadCount
) {}
