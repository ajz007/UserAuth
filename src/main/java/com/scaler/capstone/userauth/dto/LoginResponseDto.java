package com.scaler.capstone.userauth.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoginResponseDto {
    String accessToken;
    String tokenType;
    long expiresIn;
    UserDto user;
}
