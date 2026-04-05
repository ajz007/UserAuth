package com.scaler.capstone.userauth.auth;

import com.scaler.capstone.userauth.dto.LoginResponseDto;
import com.scaler.capstone.userauth.dto.UserDto;
import com.scaler.capstone.userauth.login.dtos.LoginRequestDto;
import com.scaler.capstone.userauth.login.dtos.SignupRequestDto;

public interface IAuthService {
    UserDto signup(SignupRequestDto signupRequestDto);

    LoginResponseDto login(LoginRequestDto loginRequestDto);

    UserDto getCurrentUser(String email);
}
