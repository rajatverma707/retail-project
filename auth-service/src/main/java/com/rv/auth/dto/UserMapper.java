package com.rv.auth.dto;

import com.rv.auth.entity.User;

public class UserMapper {

    public static UserResponseDTO toDto(User user) {
        return new UserResponseDTO(
                user.getUser_id(),
                user.getName(),
                user.getEmail(),
                user.getRoles().stream().findFirst().orElse(null)
        );
    }
}
