package com.bookexchange.trade.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CounterTradeRequest(
        @NotEmpty List<Long> offeredBookIds,
        @NotEmpty List<Long> requestedBookIds,
        @NotNull String note
) {}
