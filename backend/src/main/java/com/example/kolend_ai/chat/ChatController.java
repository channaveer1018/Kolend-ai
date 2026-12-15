
package com.example.kolend_ai.chat;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.kolend_ai.user.User;
import com.example.kolend_ai.user.UserService;
import com.example.kolend_ai.chat.dto.CreateConversationRequest;
import com.example.kolend_ai.chat.dto.SendMessageRequest;
import com.example.kolend_ai.chat.dto.ChatResponse;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final UserService userService;

    public ChatController(
            ChatService chatService,
            UserService userService) {
        this.chatService = chatService;
        this.userService = userService;
    }

    // CREATE NEW CONVERSATION
    @PostMapping("/conversations")
    public ChatConversation createConversation(
            @RequestBody CreateConversationRequest request,
            Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName());

        return chatService.createConversation(
                user.getId(), request.title());
    }

    // GET ALL USER CONVERSATIONS
    @GetMapping("/conversations")
    public List<ChatConversation> getConversations(
            Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName());

        return chatService.getConversations(user.getId());
    }

    // SEND MESSAGE
    @PostMapping("/messages")
    public ChatResponse sendMessage(
            @RequestBody SendMessageRequest request,
            Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName());

        ChatMessage message = chatService.sendMessage(
                user.getId(),
                request.conversationId(),
                request.content());

        return new ChatResponse(
                message.getId(),
                message.getConversationId(),
                message.getRole(),
                message.getContent(),
                message.getCreatedAt());
    }

    // GET CHAT HISTORY
    @GetMapping("/conversations/{conversationId}/messages")
    public List<ChatResponse> getChatHistory(
            @PathVariable String conversationId,
            Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName());

        return chatService.getChatHistory(
                user.getId(), conversationId)
                .stream()
                .map(message -> new ChatResponse(
                        message.getId(),
                        message.getConversationId(),
                        message.getRole(),
                        message.getContent(),
                        message.getCreatedAt()))
                .toList();
    }
}
