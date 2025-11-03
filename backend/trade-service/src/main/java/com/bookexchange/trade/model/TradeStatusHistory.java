package com.bookexchange.trade.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity @Table(name="trade_status_history")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TradeStatusHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="trade_id", nullable=false)
    private Long tradeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=24)
    private TradeStatus status;

    @Column(name="by_user", nullable=false, length=64)
    private String byUser;

    @Column(length=500)
    private String note;

    @Column(name="at_time", updatable=false, insertable=false)
    private Instant atTime;
}
