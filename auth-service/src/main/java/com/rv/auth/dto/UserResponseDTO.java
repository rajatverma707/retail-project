package com.rv.auth.dto;

import com.rv.auth.entity.Role;

public record UserResponseDTO(
        Integer id,
        String name,
        String email,
        Role role
) {}

