package com.bookx.messaging.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.Set;

@Entity @Table(name = "threads")
@Getter @Setter @NoArgsConstructor
public class Thread {
    @Id @Column(length = 36) @UuidGenerator
    private String id;

    @Column(name = "exchange_id", nullable = false, unique = true, length = 36)
    private String exchangeId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @OneToMany(mappedBy = "thread", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<ThreadParticipant> participants;
}
