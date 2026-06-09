package com.scaler.capstone.userauth.login.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Login request payload")
public class LoginRequestDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(description = "Registered email address", example = "demo@example.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Schema(description = "Plain text password", example = "password123")
    private String password;
}
