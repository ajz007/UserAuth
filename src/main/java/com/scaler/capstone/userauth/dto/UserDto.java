package com.scaler.capstone.userauth.dto;

import com.scaler.capstone.userauth.model.Role;
import com.scaler.capstone.userauth.model.User;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserDto {
    Long id;
    String fullName;
    String email;
    Role role;

    public static UserDto from(User user) {
        return UserDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}
