package com.bookx.messaging.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record CreateThreadRequest(
        @NotBlank String exchangeId,
        List<String> participants // optional; used if trade-service not contacted
) {}
