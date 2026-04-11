package com.scaler.capstone.userauth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(description = "JWT login response")
public class LoginResponseDto {
    @Schema(example = "eyJhbGciOiJIUzI1NiJ9...")
    String accessToken;
    @Schema(example = "Bearer")
    String tokenType;
    @Schema(example = "3600")
    long expiresIn;
    UserDto user;
}
