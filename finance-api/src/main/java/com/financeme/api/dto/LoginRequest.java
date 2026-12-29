package com.financeme.api.dto;

public record LoginRequest(
        String email,
        String password
) {}