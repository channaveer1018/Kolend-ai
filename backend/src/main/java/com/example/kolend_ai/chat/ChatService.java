
package com.example.kolend_ai.chat;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ChatService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;

    public ChatService(
            ChatConversationRepository conversationRepository,
            ChatMessageRepository messageRepository) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
    }

    // CREATE CONVERSATION
    public ChatConversation createConversation(String userId, String title) {

        ChatConversation conversation = new ChatConversation();

        conversation.setUserId(userId);
        conversation.setTitle(title);

        return conversationRepository.save(conversation);
    }

    // GET USER CONVERSATIONS
    public List<ChatConversation> getConversations(String userId) {

        return conversationRepository
                .findByUserIdOrderByUpdatedAtDesc(userId);
    }

    // SEND AND SAVE MESSAGE
    public ChatMessage sendMessage(
            String userId,
            String conversationId,
            String content) {

        ChatConversation conversation = conversationRepository
                .findById(conversationId)
                .filter(c -> c.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found"));

        ChatMessage message = new ChatMessage();

        message.setUserId(userId);
        message.setConversationId(conversationId);
        message.setRole("user");
        message.setContent(content);

        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);

        return messageRepository.save(message);
    }

    // GET CHAT HISTORY
    public List<ChatMessage> getChatHistory(
            String userId,
            String conversationId) {

        boolean owned = conversationRepository.findById(conversationId)
                .filter(c -> c.getUserId().equals(userId))
                .isPresent();

        if (!owned) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Conversation not found");
        }

        return messageRepository
                .findByConversationIdAndUserIdOrderByCreatedAtAsc(
                        conversationId, userId);
    }
}
