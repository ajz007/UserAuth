package com.scaler.capstone.userauth.dto;

import com.scaler.capstone.userauth.model.Role;
import com.scaler.capstone.userauth.model.User;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(description = "Authenticated user summary")
public class UserDto {
    @Schema(example = "1")
    Long id;
    @Schema(example = "Ajit Shukla")
    String fullName;
    @Schema(example = "ajit@example.com")
    String email;
    @Schema(example = "CUSTOMER")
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
