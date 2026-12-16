
package com.example.kolend_ai.ai;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.example.kolend_ai.chat.ChatMessage;
import com.example.kolend_ai.memory.UserMemory;

@Service
public class AIService {

    private final ChatClient chatClient;

    public AIService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    // Existing Gemini test method
    public String generateResponse(String message) {
        return chatClient
                .prompt()
                .user(message)
                .call()
                .content();
    }
    
    public String generateResponse(
            List<ChatMessage> history,
            List<UserMemory> memories,
            String message) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("You are KOLEND AI, a helpful personal AI assistant.\n\n");

        prompt.append("SAVED USER MEMORIES:\n");

        for (UserMemory memory : memories) {
            prompt.append("- ")
                  .append(memory.getCategory())
                  .append(": ")
                  .append(memory.getContent())
                  .append("\n");
        }

        prompt.append("\nPREVIOUS CONVERSATION:\n");

        for (ChatMessage chatMessage : history) {
            prompt.append(chatMessage.getRole().toUpperCase())
                  .append(": ")
                  .append(chatMessage.getContent())
                  .append("\n");
        }

        prompt.append("\nCURRENT USER MESSAGE:\n");
        prompt.append(message);

        return chatClient
                .prompt()
                .user(prompt.toString())
                .call()
                .content();
    }

public String extractMemory(String message) {

    String prompt = """
            Analyze the user's message.

            Extract one useful, long-term personal fact or preference
            explicitly stated by the user.

            Do not guess or invent information.
            Do not save temporary requests, questions or greetings.
            If there is no useful information, return NONE.

            Return exactly this format:
            category|memory content

            Example:
            preference|My favourite programming language is Java.

            User message:
            """ + message;

    return chatClient
            .prompt()
            .user(prompt)
            .call()
            .content()
            .trim();
}


    // New conversation memory method
    public String generateResponse(List<ChatMessage> history, String message) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("You are KOLEND AI, a helpful personal AI assistant.\n");
        prompt.append("Use the conversation history to understand context.\n");
        prompt.append("Answer naturally and remember previous messages in this conversation.\n\n");

        prompt.append("CONVERSATION HISTORY:\n");

        for (ChatMessage chatMessage : history) {
            prompt.append(chatMessage.getRole().toUpperCase())
                  .append(": ")
                  .append(chatMessage.getContent())
                  .append("\n");
        }

        prompt.append("\nUSER: ").append(message);

        return chatClient
                .prompt()
                .user(prompt.toString())
                .call()
                .content();
    }
}
