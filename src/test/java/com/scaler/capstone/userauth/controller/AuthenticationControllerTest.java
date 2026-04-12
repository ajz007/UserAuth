package com.scaler.capstone.userauth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.scaler.capstone.userauth.auth.AuthService;
import com.scaler.capstone.userauth.dto.LoginResponseDto;
import com.scaler.capstone.userauth.dto.UserDto;
import com.scaler.capstone.userauth.exceptions.UserAlreadyExistException;
import com.scaler.capstone.userauth.login.dtos.LoginRequestDto;
import com.scaler.capstone.userauth.login.dtos.SignupRequestDto;
import com.scaler.capstone.userauth.model.Role;
import com.scaler.capstone.userauth.security.CustomUserDetailsService;
import com.scaler.capstone.userauth.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthenticationController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void signupReturnsCreatedUser() throws Exception {
        SignupRequestDto request = new SignupRequestDto();
        request.setFullName("Ajit Shukla");
        request.setEmail("ajit@example.com");
        request.setPassword("password123");

        UserDto response = UserDto.builder()
                .id(1L)
                .fullName("Ajit Shukla")
                .email("ajit@example.com")
                .role(Role.CUSTOMER)
                .build();

        when(authService.signup(any(SignupRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("ajit@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"));
    }

    @Test
    void signupReturnsConflictForDuplicateUser() throws Exception {
        SignupRequestDto request = new SignupRequestDto();
        request.setFullName("Ajit Shukla");
        request.setEmail("ajit@example.com");
        request.setPassword("password123");

        when(authService.signup(any(SignupRequestDto.class)))
                .thenThrow(new UserAlreadyExistException("User already exists for email: ajit@example.com"));

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$").value("User already exists for email: ajit@example.com"));
    }

    @Test
    void signupReturnsBadRequestForInvalidBody() throws Exception {
        SignupRequestDto request = new SignupRequestDto();
        request.setFullName("");
        request.setEmail("bad-email");
        request.setPassword("short");

        mockMvc.perform(post("/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginReturnsTokenPayload() throws Exception {
        LoginRequestDto request = new LoginRequestDto();
        request.setEmail("ajit@example.com");
        request.setPassword("password123");

        LoginResponseDto response = LoginResponseDto.builder()
                .accessToken("jwt-token")
                .tokenType("Bearer")
                .expiresIn(3600L)
                .user(UserDto.builder()
                        .id(1L)
                        .fullName("Ajit Shukla")
                        .email("ajit@example.com")
                        .role(Role.CUSTOMER)
                        .build())
                .build();

        when(authService.login(any(LoginRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt-token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("ajit@example.com"));
    }

    @Test
    void currentUserReturnsAuthenticatedUser() throws Exception {
        UserDto response = UserDto.builder()
                .id(1L)
                .fullName("Ajit Shukla")
                .email("ajit@example.com")
                .role(Role.CUSTOMER)
                .build();

        when(authService.getCurrentUser(eq("ajit@example.com"))).thenReturn(response);

        mockMvc.perform(get("/auth/me")
                        .principal(new UsernamePasswordAuthenticationToken("ajit@example.com", "ignored")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ajit@example.com"))
                .andExpect(jsonPath("$.fullName").value("Ajit Shukla"));
    }
}
