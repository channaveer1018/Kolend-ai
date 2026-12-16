
package com.example.kolend_ai.chat;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.kolend_ai.ai.AIService;
import com.example.kolend_ai.memory.MemoryService;

@Service
public class ChatService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final AIService aiService;
    private final MemoryService memoryService;

    public ChatService(
            ChatConversationRepository conversationRepository,
            ChatMessageRepository messageRepository,
            AIService aiService,
            MemoryService memoryService) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.aiService = aiService;
        this.memoryService = memoryService;
    }

    // CREATE CONVERSATION
    public ChatConversation createConversation(
            String userId, String title) {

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

    // SEND MESSAGE AND GET AI RESPONSE
    public ChatMessage sendMessage(
            String userId,
            String conversationId,
            String content) {

        ChatConversation conversation = conversationRepository
                .findById(conversationId)
                .filter(c -> c.getUserId().equals(userId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Conversation not found"));

        // Get previous conversation messages
        List<ChatMessage> previousMessages =
                messageRepository.findByConversationIdAndUserIdOrderByCreatedAtAsc(
                        conversationId, userId);

        // Get permanent memories from MongoDB
        var memories = memoryService.getMemories(userId);

        // Save current user message
        ChatMessage userMessage = new ChatMessage();
        userMessage.setUserId(userId);
        userMessage.setConversationId(conversationId);
        userMessage.setRole("user");
        userMessage.setContent(content);
        messageRepository.save(userMessage);

        // Generate AI response using conversation history and permanent memories
        String aiResponse = aiService.generateResponse(
                previousMessages, memories, content);
        
     // Automatically extract useful user information
        String extractedMemory = aiService.extractMemory(content);

        if (extractedMemory != null
                && !extractedMemory.equalsIgnoreCase("NONE")
                && extractedMemory.contains("|")) {

            String[] parts = extractedMemory.split("\\|", 2);

            String category = parts[0].trim();
            String memoryContent = parts[1].trim();

            if (!category.isEmpty() && !memoryContent.isEmpty()) {
                memoryService.createMemory(
                        userId,
                        memoryContent,
                        category
                );
            }
        }

        // Save assistant response
        ChatMessage assistantMessage = new ChatMessage();
        assistantMessage.setUserId(userId);
        assistantMessage.setConversationId(conversationId);
        assistantMessage.setRole("assistant");
        assistantMessage.setContent(aiResponse);
        messageRepository.save(assistantMessage);

        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);

        return assistantMessage;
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
