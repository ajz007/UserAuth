package com.scaler.capstone.userauth.controller;

import com.scaler.capstone.userauth.auth.AuthService;
import com.scaler.capstone.userauth.dto.UserDto;
import com.scaler.capstone.userauth.login.dtos.SignupRequestDto;
import com.scaler.capstone.userauth.model.User;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthService authService;

    public AuthenticationController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public UserDto signup(@Valid @RequestBody SignupRequestDto signupRequestDto) {
        User user = authService.signup(signupRequestDto.getEmailId(), signupRequestDto.getPassword());
        return from(user);
    }

    private UserDto from(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setEmailId(user.getEmailId());
        userDto.setRole(user.getRole());
        return userDto;
    }
}
