package com.bookx.messaging.repository;

import com.bookx.messaging.domain.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, String> {
    Page<Message> findByThread_IdOrderByCreatedAtAsc(String threadId, Pageable pageable);

    Optional<Message> findTop1ByThread_IdOrderByCreatedAtDesc(String threadId);
}
