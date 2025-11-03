package com.bookx.messaging.repository;

import com.bookx.messaging.domain.ThreadParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ThreadParticipantRepository extends JpaRepository<ThreadParticipant, ThreadParticipant.PK> {

    List<ThreadParticipant> findByThreadId(String threadId);

    Optional<ThreadParticipant> findByThreadIdAndUserId(String threadId, String userId);

    @Query("""
        select tp from ThreadParticipant tp
         where tp.userId = :userId
           and tp.threadId in (select t.id from Thread t)
        """)
    List<ThreadParticipant> findAllForUser(@Param("userId") String userId);

    @Query("""
        select count(m) from Message m
         where m.thread.id = :threadId
           and m.createdAt > :lastRead
           and m.senderUserId <> :userId
        """)
    long countUnread(@Param("threadId") String threadId,
                     @Param("lastRead") Instant lastRead,
                     @Param("userId") String userId);
}
