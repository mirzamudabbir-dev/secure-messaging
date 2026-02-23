package com.example.securemessaging.controller;

import com.example.securemessaging.model.Message;
import com.example.securemessaging.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private MessageRepository messageRepository;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload Message incomingMessage) {
        incomingMessage.setTimestamp(Instant.now());
        incomingMessage.setDelivered(false);
        
        Message savedMessage = messageRepository.save(incomingMessage);
        
        // Route to specific user queue
        messagingTemplate.convertAndSendToUser(
                savedMessage.getReceiverUsername(),
                "/queue/messages",
                savedMessage
        );
    }
    
    @MessageMapping("/chat.ack")
    public void ackMessage(@Payload Long messageId) {
        messageRepository.findById(messageId).ifPresent(msg -> {
            msg.setDelivered(true);
            messageRepository.save(msg);
        });
    }
}
