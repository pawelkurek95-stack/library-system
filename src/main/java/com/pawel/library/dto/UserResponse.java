package com.pawel.library.dto;

import com.pawel.library.Role;
import com.pawel.library.User;

public record UserResponse(
        Integer id,
        String name,
        String email,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}