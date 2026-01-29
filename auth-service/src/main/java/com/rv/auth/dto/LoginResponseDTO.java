package com.rv.auth.dto;


public record LoginResponseDTO(
		String message,
        String accessToken,
        String tokenType,
        long expiresIn
) {}
