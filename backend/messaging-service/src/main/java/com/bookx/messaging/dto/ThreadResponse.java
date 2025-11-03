package com.bookx.messaging.dto;

import java.util.List;

public record ThreadResponse(
        String threadId,
        String exchangeId,
        List<String> participants
) {}
