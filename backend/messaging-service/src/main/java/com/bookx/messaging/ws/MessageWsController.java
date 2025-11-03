package com.bookx.messaging.ws;

import com.bookx.messaging.dto.MessageResponse;
import com.bookx.messaging.dto.SendMessageRequest;
import com.bookx.messaging.service.MessageService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class MessageWsController {

    private final MessageService service;
    private final SimpMessagingTemplate broker;

    public MessageWsController(MessageService service, SimpMessagingTemplate broker) {
        this.service = service;
        this.broker = broker;
    }

    @MessageMapping("/threads/{threadId}/message")
    public void send(@DestinationVariable String threadId, SendMessageRequest req) {
        MessageResponse saved = service.send(threadId, req);
        broker.convertAndSend("/topic/threads/" + threadId, saved);
    }
}
