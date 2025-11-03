package com.bookexchange.trade.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity @Table(name = "trades")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Trade {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="proposer_id", nullable=false, length=64)
    private String proposerId;

    @Column(name="responder_id", nullable=false, length=64)
    private String responderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=24)
    private TradeStatus status;

    @Column(length=500)
    private String note;

    @Column(name="created_at", updatable=false, insertable=false)
    private Instant createdAt;

    @Column(name="updated_at", updatable=false, insertable=false)
    private Instant updatedAt;
}
