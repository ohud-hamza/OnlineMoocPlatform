package com.mooc.onlinemooc.service;

import com.mooc.onlinemooc.entity.Message;

import java.util.List;

public interface MessageService {

    Message getMessageById(Long id);

    List<Message> getAllMessages();

    List<Message> getMessagesBySender(Long senderId);

    List<Message> getMessagesByReceiver(Long receiverId);

    List<Message> getUnreadMessages(Long receiverId);

    Message sendMessage(Message message);

    Message markRead(Long id);

    void deleteMessage(Long id);
}
