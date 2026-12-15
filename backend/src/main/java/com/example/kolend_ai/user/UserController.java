
package com.example.kolend_ai.user;

import java.time.Instant;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // GET CURRENT LOGGED-IN USER
    @GetMapping("/me")
    public UserResponse getCurrentUser(Authentication authentication) {

        User user = userService.getUserByEmail(authentication.getName());

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreatedAt(),
                user.isEnabled()
        );
    }

    // SAFE USER RESPONSE
    public record UserResponse(
            String id,
            String username,
            String email,
            Instant createdAt,
            boolean enabled
    ) {}
}
