package com.mooc.onlinemooc.controller;

import com.mooc.onlinemooc.entity.Message;
import com.mooc.onlinemooc.service.MessageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    // Get all messages
    @GetMapping
    public ResponseEntity<List<Message>> getAllMessages() {
        return ResponseEntity.ok(
                messageService.getAllMessages());
    }

    // Get message by ID
    @GetMapping("/{id}")
    public ResponseEntity<Message> getMessageById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                messageService.getMessageById(id));
    }

    // Get all messages sent by a user
    @GetMapping("/sender/{senderId}")
    public ResponseEntity<List<Message>> getMessagesBySender(
            @PathVariable Long senderId) {
        return ResponseEntity.ok(
                messageService.getMessagesBySender(senderId));
    }

    // Get all messages received by a user
    @GetMapping("/receiver/{receiverId}")
    public ResponseEntity<List<Message>> getMessagesByReceiver(
            @PathVariable Long receiverId) {
        return ResponseEntity.ok(
                messageService.getMessagesByReceiver(receiverId));
    }

    // Get unread messages of a receiver
    @GetMapping("/receiver/{receiverId}/unread")
    public ResponseEntity<List<Message>> getUnreadMessages(
            @PathVariable Long receiverId) {
        return ResponseEntity.ok(
                messageService.getUnreadMessages(receiverId));
    }

    // Send a message
    @PostMapping
    public ResponseEntity<Message> sendMessage(
            @RequestBody Message message) {
        Message sentMessage =
                messageService.sendMessage(message);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sentMessage);
    }

    // Mark a message as read
    @PutMapping("/{id}/read")
    public ResponseEntity<Message> markRead(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                messageService.markRead(id));
    }

    // Delete a message
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMessage(
            @PathVariable Long id) {
        messageService.deleteMessage(id);
        return ResponseEntity.noContent().build();
    }
}
