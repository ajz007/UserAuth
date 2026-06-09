package com.scaler.capstone.userauth.login.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Signup request payload")
public class SignupRequestDto {

    @NotBlank(message = "Full name is required")
    @Schema(description = "Full name of the user", example = "New User")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Schema(description = "Unique email address", example = "new.user@example.com")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    @Schema(description = "Plain text password to be hashed", example = "password123")
    private String password;
}
