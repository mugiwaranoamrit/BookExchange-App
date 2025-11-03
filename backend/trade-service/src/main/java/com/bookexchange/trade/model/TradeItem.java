package com.bookexchange.trade.model;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="trade_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TradeItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="trade_id", nullable=false)
    private Long tradeId;

    @Column(name="book_id", nullable=false)
    private Long bookId;

    @Column(name="owner_id", nullable=false, length=64)
    private String ownerId;

    @Column(nullable=false, length=16)
    private String side; // OFFERED or REQUESTED
}
