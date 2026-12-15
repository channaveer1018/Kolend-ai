
package com.example.kolend_ai.memory;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class MemoryService {

    private final MemoryRepository memoryRepository;

    public MemoryService(MemoryRepository memoryRepository) {
        this.memoryRepository = memoryRepository;
    }

    // Save a new memory
    public UserMemory createMemory(String userId, String content, String category) {

        UserMemory memory = new UserMemory(userId, content, category);

        return memoryRepository.save(memory);
    }

    // Get all memories of a user
    public List<UserMemory> getMemories(String userId) {

        return memoryRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Update an existing memory
    public UserMemory updateMemory(
            String userId,
            String memoryId,
            String content,
            String category) {

        UserMemory memory = memoryRepository.findByIdAndUserId(memoryId, userId)
                .orElseThrow(() -> new RuntimeException("Memory not found"));

        memory.setContent(content);
        memory.setCategory(category);

        return memoryRepository.save(memory);
    }

    // Delete a memory
    public void deleteMemory(String userId, String memoryId) {

        UserMemory memory = memoryRepository.findByIdAndUserId(memoryId, userId)
                .orElseThrow(() -> new RuntimeException("Memory not found"));

        memoryRepository.delete(memory);
    }
}
