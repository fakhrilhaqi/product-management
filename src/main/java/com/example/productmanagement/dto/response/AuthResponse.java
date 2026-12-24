package com.example.productmanagement.dto.response;

public record AuthResponse(
        String accessToken,
        String tokenType
) {
}
