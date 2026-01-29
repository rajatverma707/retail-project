package com.rv.auth.dto;

public record ResetPasswordRequestDTO(
    String token,
    String newPassword
) {}
