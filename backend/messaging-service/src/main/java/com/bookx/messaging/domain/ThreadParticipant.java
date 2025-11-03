package com.bookx.messaging.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;

@Entity @Table(name = "thread_participants")
@Getter @Setter @NoArgsConstructor
@IdClass(ThreadParticipant.PK.class)
public class ThreadParticipant {

    @Id @Column(name = "thread_id", length = 36)
    private String threadId;

    @Id @Column(name = "user_id", length = 36)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thread_id", insertable = false, updatable = false)
    private Thread thread;

    @Column(name = "last_read_at")
    private Instant lastReadAt;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class PK implements Serializable {
        private String threadId;
        private String userId;
    }
}
