package com.mooc.onlinemooc.service.Impl;

import com.mooc.onlinemooc.entity.Message;
import com.mooc.onlinemooc.exception.NotFoundException;
import com.mooc.onlinemooc.repository.MessageRepository;
import com.mooc.onlinemooc.service.MessageService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;

    public MessageServiceImpl(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Message getMessageById(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Message not found: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Message> getMessagesBySender(Long senderId) {
        return messageRepository
                .findBySenderIdOrderBySentAtDesc(senderId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Message> getMessagesByReceiver(Long receiverId) {
        return messageRepository
                .findByReceiverIdOrderBySentAtDesc(receiverId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Message> getUnreadMessages(Long receiverId) {
        return messageRepository
                .findByReceiverIdAndReadAtIsNullOrderBySentAtDesc(
                        receiverId);
    }

    @Override
    public Message sendMessage(Message message) {
        return messageRepository.save(message);
    }

    @Override
    public Message markRead(Long id) {
        Message existingMessage = getMessageById(id);

        if (existingMessage.getReadAt() == null) {
            existingMessage.setReadAt(LocalDateTime.now());
        }

        return messageRepository.save(existingMessage);
    }

    @Override
    public void deleteMessage(Long id) {
        Message message = getMessageById(id);
        messageRepository.delete(message);
    }
}
