package com.bookx.messaging.service;

import com.bookx.messaging.domain.Message;
import com.bookx.messaging.domain.Thread;
import com.bookx.messaging.dto.MessageResponse;
import com.bookx.messaging.dto.SendMessageRequest;
import com.bookx.messaging.error.ApiException;
import com.bookx.messaging.repository.MessageRepository;
import com.bookx.messaging.repository.ThreadRepository;
import com.bookx.messaging.security.CurrentUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
public class MessageService {
    private final MessageRepository messageRepo;
    private final ThreadRepository threadRepo;
    private final ThreadService threadService;

    public MessageService(MessageRepository messageRepo, ThreadRepository threadRepo, ThreadService threadService) {
        this.messageRepo = messageRepo;
        this.threadRepo = threadRepo;
        this.threadService = threadService;
    }

    @Transactional
    public MessageResponse send(String threadId, SendMessageRequest req) {
        var me = CurrentUser.id();
        threadService.assertParticipant(threadId, me);
        if (req.content().isBlank()) throw new ApiException(HttpStatus.BAD_REQUEST, "content is blank");

        Thread t = threadRepo.findById(threadId).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Thread not found"));
        var msg = new Message();
        msg.setThread(t);
        msg.setSenderUserId(me);
        msg.setContent(req.content().trim());
        msg = messageRepo.save(msg);
        return new MessageResponse(msg.getId(), threadId, me, msg.getContent(), msg.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public Page<com.bookx.messaging.dto.MessageResponse> list(String threadId, int page, int size) {
        var me = CurrentUser.id();
        threadService.assertParticipant(threadId, me);
        Page<Message> p = messageRepo.findByThread_IdOrderByCreatedAtAsc(threadId, PageRequest.of(page, size));
        return p.map(m -> new MessageResponse(m.getId(), threadId, m.getSenderUserId(), m.getContent(), m.getCreatedAt()));
    }
}
