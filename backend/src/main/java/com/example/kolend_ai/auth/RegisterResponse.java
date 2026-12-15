
package com.example.kolend_ai.auth;

import java.time.Instant;

public record RegisterResponse(
    String id,
    String username,
    String email,
    Instant createdAt,
    boolean enabled
) {}
