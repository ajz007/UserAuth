package com.scaler.capstone.userauth.auth;

import com.scaler.capstone.userauth.dto.LoginResponseDto;
import com.scaler.capstone.userauth.dto.UserDto;
import com.scaler.capstone.userauth.exceptions.InvalidCredentialsException;
import com.scaler.capstone.userauth.exceptions.UserAlreadyExistException;
import com.scaler.capstone.userauth.exceptions.UserNotFoundException;
import com.scaler.capstone.userauth.login.dtos.LoginRequestDto;
import com.scaler.capstone.userauth.login.dtos.SignupRequestDto;
import com.scaler.capstone.userauth.model.User;
import com.scaler.capstone.userauth.repository.UserRepo;
import com.scaler.capstone.userauth.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService implements IAuthService {

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepo userRepo, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public UserDto signup(SignupRequestDto signupRequestDto) {
        if (userRepo.existsByEmail(signupRequestDto.getEmail())) {
            throw new UserAlreadyExistException("User already exists for email: " + signupRequestDto.getEmail());
        }

        User user = new User();
        user.setFullName(signupRequestDto.getFullName());
        user.setEmail(signupRequestDto.getEmail());
        user.setPassword(passwordEncoder.encode(signupRequestDto.getPassword()));

        return UserDto.from(userRepo.save(user));
    }

    @Override
    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        User user = userRepo.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(loginRequestDto.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name());
        return LoginResponseDto.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresIn(jwtService.getExpirationSeconds())
                .user(UserDto.from(user))
                .build();
    }

    @Override
    public UserDto getCurrentUser(String email) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found for email: " + email));
        return UserDto.from(user);
    }
}
