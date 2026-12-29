
package com.financeme.api.dto;

public record AuthResponse(
        String message,
        String token,
        Long userId,
        String name,
        String email
) {}
