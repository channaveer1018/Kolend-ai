
package com.example.kolend_ai.chat;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatMessageRepository
        extends MongoRepository<ChatMessage, String> {

    List<ChatMessage> findByConversationIdAndUserIdOrderByCreatedAtAsc(
            String conversationId,
            String userId
    );
}
