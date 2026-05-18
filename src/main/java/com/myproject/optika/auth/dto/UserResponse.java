package com.myproject.optika.auth.dto;

import com.myproject.optika.auth.entity.User;

import java.util.List;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String phone,
        String firstName,
        String lastName,
        List<String> roles,
        boolean active
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getPhone(),
                user.getFirstName(),
                user.getLastName(),
                user.getRoles().stream().map(r -> r.getName().name()).toList(),
                user.isActive()
        );
    }
}
