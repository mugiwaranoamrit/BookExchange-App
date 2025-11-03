package com.bookx.messaging.dto;

import java.time.Instant;

public record MarkReadRequest(Instant upToTime) {}
