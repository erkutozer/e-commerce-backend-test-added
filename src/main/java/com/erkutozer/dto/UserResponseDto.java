package com.erkutozer.dto;

import com.erkutozer.entity.Role;
import com.erkutozer.entity.User;

public record UserResponseDto(
        Long id,
        String email,
        String fullName,
        Role role
) {

    public static UserResponseDto from(User user){
        return new UserResponseDto(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole()
        );
    }
}
