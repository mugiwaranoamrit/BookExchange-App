package com.bookx.messaging.repository;

import com.bookx.messaging.domain.Thread;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThreadRepository extends JpaRepository<Thread, String> {
    Optional<Thread> findByExchangeId(String exchangeId);
}
