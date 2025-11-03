package com.bookexchange.trade.dto;

import com.bookexchange.trade.model.TradeStatus;
import lombok.*;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeResponse {
    private Long id;
    private String proposerId;
    private String responderId;
    private TradeStatus status;
    private String note;
    private List<Long> offeredBookIds;
    private List<Long> requestedBookIds;
    private Instant  createdAt;
    private Instant  updatedAt;

    // NEW:
    private String proposerUsername;
    private String responderUsername;
}

