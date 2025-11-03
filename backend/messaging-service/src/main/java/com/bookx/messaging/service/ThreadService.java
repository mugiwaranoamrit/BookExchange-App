package com.bookx.messaging.service;

import com.bookx.messaging.client.TradeClient;
import com.bookx.messaging.domain.Thread;
import com.bookx.messaging.domain.ThreadParticipant;
import com.bookx.messaging.dto.*;
import com.bookx.messaging.error.ApiException;
import com.bookx.messaging.repository.MessageRepository;
import com.bookx.messaging.repository.ThreadParticipantRepository;
import com.bookx.messaging.repository.ThreadRepository;
import com.bookx.messaging.security.CurrentUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class ThreadService {
    private final ThreadRepository threadRepo;
    private final ThreadParticipantRepository participantRepo;
    private final MessageRepository messageRepo;
    private final TradeClient tradeClient;

    public ThreadService(ThreadRepository threadRepo,
                         ThreadParticipantRepository participantRepo,
                         MessageRepository messageRepo,
                         TradeClient tradeClient) {
        this.threadRepo = threadRepo;
        this.participantRepo = participantRepo;
        this.messageRepo = messageRepo;
        this.tradeClient = tradeClient;
    }

    @Transactional
    public ThreadResponse createOrGet(CreateThreadRequest req) {
        var me = CurrentUser.id();
        if (StringUtils.isBlank(me)) throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthenticated");

        var existing = threadRepo.findByExchangeId(req.exchangeId());
        if (existing.isPresent()) {
            var t = existing.get();
            assertParticipant(t.getId(), me);
            var participants = participantRepo.findByThreadId(t.getId()).stream().map(ThreadParticipant::getUserId).toList();
            return new ThreadResponse(t.getId(), t.getExchangeId(), participants);
        }

        // --- changed: catch trade-service errors and fall back to request body
        List<String> fromTrade = null;
        try {
            fromTrade = tradeClient.getParticipants(req.exchangeId());
        } catch (Exception ex) {
            // log.warn("trade-service unavailable for exchange {}: {}", req.exchangeId(), ex.toString());
        }

        List<String> participants;
        if (fromTrade != null && fromTrade.size() >= 2) {
            participants = fromTrade;
        } else if (req.participants() != null && req.participants().size() >= 2) {
            participants = req.participants();
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "participants required when trade-service unavailable");
        }

        participants = participants.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();

        if (!participants.contains(me))
            throw new ApiException(HttpStatus.FORBIDDEN, "You are not part of this exchange");

        var t = new Thread();
        t.setExchangeId(req.exchangeId());
        t = threadRepo.save(t);

        for (var uid : participants) {
            var tp = new ThreadParticipant();
            tp.setThreadId(t.getId());
            tp.setUserId(uid);
            tp.setThread(t);
            tp.setLastReadAt(Instant.EPOCH.plusSeconds(1));
            participantRepo.save(tp);
        }

        return new ThreadResponse(t.getId(), t.getExchangeId(), participants);
    }


    @Transactional(readOnly = true)
    public PageResponse<ThreadSummaryResponse> listMyThreads(int page, int size) {
        var me = CurrentUser.id();
        var myLinks = participantRepo.findAllForUser(me);
        var content = new ArrayList<ThreadSummaryResponse>();
        for (var tp : myLinks.stream().skip((long) page * size).limit(size).toList()) {
            var t = threadRepo.findById(tp.getThreadId()).orElseThrow();
            var participants = participantRepo.findByThreadId(t.getId()).stream().map(ThreadParticipant::getUserId).toList();
            var lastPage = messageRepo.findByThread_IdOrderByCreatedAtAsc(t.getId(), PageRequest.of(0, 1).withSort(org.springframework.data.domain.Sort.by("createdAt").descending()));
            String snippet = null; Instant lastAt = null;
            if (!lastPage.isEmpty() && !lastPage.getContent().isEmpty()) {
                var last = lastPage.getContent().get(0);
                snippet = last.getContent().length() > 50 ? last.getContent().substring(0, 50) + "…" : last.getContent();
                lastAt = last.getCreatedAt();
            }
            long unread = 0;
            if (tp.getLastReadAt() != null && lastAt != null) {
                unread = participantRepo.countUnread(t.getId(), tp.getLastReadAt(), me);
            } else if (lastAt != null) {
                unread = participantRepo.countUnread(t.getId(), Instant.EPOCH, me);
            }
            content.add(new ThreadSummaryResponse(t.getId(), t.getExchangeId(), participants, snippet, lastAt, unread));
        }
        var total = myLinks.size();
        var pages = (int) Math.ceil((double) total / size);
        return new PageResponse<>(content, page, size, total, pages);
    }

    @Transactional(readOnly = true)
    public ThreadResponse get(String threadId) {
        var me = CurrentUser.id();
        assertParticipant(threadId, me);
        var t = threadRepo.findById(threadId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Thread not found"));
        var participants = participantRepo.findByThreadId(threadId).stream().map(ThreadParticipant::getUserId).toList();
        return new ThreadResponse(threadId, t.getExchangeId(), participants);
    }

    @Transactional
    public void markRead(String threadId, Instant upTo) {
        var me = CurrentUser.id();
        var tp = participantRepo.findByThreadIdAndUserId(threadId, me)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Not a participant"));
        tp.setLastReadAt(upTo == null ? Instant.now() : upTo);
        participantRepo.save(tp);
    }

    public void assertParticipant(String threadId, String userId) {
        participantRepo.findByThreadIdAndUserId(threadId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Not a participant"));
    }
}
