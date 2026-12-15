
package com.example.kolend_ai.memory;

import com.example.kolend_ai.user.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService memoryService;
    private final UserService userService;

    public MemoryController(
            MemoryService memoryService,
            UserService userService) {
        this.memoryService = memoryService;
        this.userService = userService;
    }

    private String getUserId(Authentication authentication) {
        return userService.getUserByEmail(authentication.getName()).getId();
    }

    @PostMapping
    public ResponseEntity<UserMemory> createMemory(
            @RequestBody MemoryRequest request,
            Authentication authentication) {

        String userId = getUserId(authentication);

        UserMemory memory = memoryService.createMemory(
                userId,
                request.getContent(),
                request.getCategory()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(memory);
    }

    @GetMapping
    public ResponseEntity<List<UserMemory>> getMemories(
            Authentication authentication) {

        String userId = getUserId(authentication);

        return ResponseEntity.ok(memoryService.getMemories(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserMemory> updateMemory(
            @PathVariable String id,
            @RequestBody MemoryRequest request,
            Authentication authentication) {

        String userId = getUserId(authentication);

        UserMemory memory = memoryService.updateMemory(
                userId,
                id,
                request.getContent(),
                request.getCategory()
        );

        return ResponseEntity.ok(memory);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMemory(
            @PathVariable String id,
            Authentication authentication) {

        String userId = getUserId(authentication);

        memoryService.deleteMemory(userId, id);

        return ResponseEntity.ok("Memory deleted successfully");
    }
}
