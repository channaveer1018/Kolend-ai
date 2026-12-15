
package com.example.kolend_ai.chat;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatConversationRepository
        extends MongoRepository<ChatConversation, String> {

    List<ChatConversation> findByUserIdOrderByUpdatedAtDesc(String userId);
}
