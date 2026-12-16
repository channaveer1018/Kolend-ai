
package com.example.kolend_ai.memory;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface MemoryRepository extends MongoRepository<UserMemory, String> {

    List<UserMemory> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<UserMemory> findByIdAndUserId(String id, String userId);
    boolean existsByUserIdAndContentIgnoreCase(
            String userId, String content);
}
