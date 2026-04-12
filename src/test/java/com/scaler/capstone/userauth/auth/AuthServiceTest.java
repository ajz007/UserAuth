package com.scaler.capstone.userauth.auth;

import com.scaler.capstone.userauth.dto.LoginResponseDto;
import com.scaler.capstone.userauth.dto.UserDto;
import com.scaler.capstone.userauth.exceptions.InvalidCredentialsException;
import com.scaler.capstone.userauth.exceptions.UserAlreadyExistException;
import com.scaler.capstone.userauth.exceptions.UserNotFoundException;
import com.scaler.capstone.userauth.login.dtos.LoginRequestDto;
import com.scaler.capstone.userauth.login.dtos.SignupRequestDto;
import com.scaler.capstone.userauth.model.Role;
import com.scaler.capstone.userauth.model.User;
import com.scaler.capstone.userauth.repository.UserRepo;
import com.scaler.capstone.userauth.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepo userRepo;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void signupCreatesUserWithEncodedPassword() {
        SignupRequestDto request = new SignupRequestDto();
        request.setFullName("Ajit Shukla");
        request.setEmail("ajit@example.com");
        request.setPassword("password123");

        when(userRepo.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encoded-password");
        when(userRepo.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserDto response = authService.signup(request);

        ArgumentCaptor<User> savedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepo).save(savedUserCaptor.capture());
        User savedUser = savedUserCaptor.getValue();

        assertThat(savedUser.getFullName()).isEqualTo("Ajit Shukla");
        assertThat(savedUser.getEmail()).isEqualTo("ajit@example.com");
        assertThat(savedUser.getPassword()).isEqualTo("encoded-password");
        assertThat(savedUser.getRole()).isEqualTo(Role.CUSTOMER);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFullName()).isEqualTo("Ajit Shukla");
        assertThat(response.getEmail()).isEqualTo("ajit@example.com");
        assertThat(response.getRole()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void signupRejectsDuplicateEmail() {
        SignupRequestDto request = new SignupRequestDto();
        request.setEmail("ajit@example.com");

        when(userRepo.existsByEmail(request.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authService.signup(request))
                .isInstanceOf(UserAlreadyExistException.class)
                .hasMessageContaining("ajit@example.com");

        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        LoginRequestDto request = new LoginRequestDto();
        request.setEmail("ajit@example.com");
        request.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setFullName("Ajit Shukla");
        user.setEmail("ajit@example.com");
        user.setPassword("encoded-password");
        user.setRole(Role.CUSTOMER);

        when(userRepo.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(true);
        when(jwtService.generateToken(user.getEmail(), user.getRole().name())).thenReturn("jwt-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        LoginResponseDto response = authService.login(request);

        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        assertThat(response.getExpiresIn()).isEqualTo(3600L);
        assertThat(response.getUser().getEmail()).isEqualTo("ajit@example.com");
    }

    @Test
    void loginRejectsInvalidPassword() {
        LoginRequestDto request = new LoginRequestDto();
        request.setEmail("ajit@example.com");
        request.setPassword("wrong-password");

        User user = new User();
        user.setEmail("ajit@example.com");
        user.setPassword("encoded-password");

        when(userRepo.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void getCurrentUserReturnsMappedUser() {
        User user = new User();
        user.setId(11L);
        user.setFullName("Ajit Shukla");
        user.setEmail("ajit@example.com");
        user.setRole(Role.CUSTOMER);

        when(userRepo.findByEmail("ajit@example.com")).thenReturn(Optional.of(user));

        UserDto response = authService.getCurrentUser("ajit@example.com");

        assertThat(response.getId()).isEqualTo(11L);
        assertThat(response.getEmail()).isEqualTo("ajit@example.com");
        assertThat(response.getFullName()).isEqualTo("Ajit Shukla");
        assertThat(response.getRole()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    void getCurrentUserThrowsWhenMissing() {
        when(userRepo.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.getCurrentUser("missing@example.com"))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("missing@example.com");
    }
}
