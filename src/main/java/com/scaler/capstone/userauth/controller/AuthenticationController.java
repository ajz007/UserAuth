package com.scaler.capstone.userauth.controller;

import com.scaler.capstone.userauth.auth.AuthService;
import com.scaler.capstone.userauth.dto.LoginResponseDto;
import com.scaler.capstone.userauth.dto.UserDto;
import com.scaler.capstone.userauth.login.dtos.LoginRequestDto;
import com.scaler.capstone.userauth.login.dtos.SignupRequestDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Auth", description = "Authentication and current-user endpoints")
public class AuthenticationController {

    private final AuthService authService;

    public AuthenticationController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    @Operation(summary = "Register a new user", description = "Creates a new account with the default customer role.")
    public UserDto signup(@Valid @RequestBody SignupRequestDto signupRequestDto) {
        return authService.signup(signupRequestDto);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate a user", description = "Verifies email and password, then returns a JWT access token.")
    public LoginResponseDto login(@Valid @RequestBody LoginRequestDto loginRequestDto) {
        return authService.login(loginRequestDto);
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns the currently authenticated user.", security = @SecurityRequirement(name = "bearerAuth"))
    public UserDto currentUser(Authentication authentication) {
        return authService.getCurrentUser(authentication.getName());
    }
}
