package com.scaler.capstone.userauth.controller;

import com.scaler.capstone.userauth.exceptions.AuthException;
import com.scaler.capstone.userauth.exceptions.UserAlreadyExistException;
import com.scaler.capstone.userauth.exceptions.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void duplicateUserMapsToConflict() {
        ResponseEntity<String> response =
                handler.handleDuplicateUser(new UserAlreadyExistException("duplicate"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isEqualTo("duplicate");
    }

    @Test
    void authFailureMapsToUnauthorized() {
        ResponseEntity<String> response =
                handler.handleUnauthorized(new AuthException("bad token"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("bad token");
    }

    @Test
    void badRequestMapsToBadRequest() {
        ResponseEntity<String> response =
                handler.handleBadRequest(new HttpMessageNotReadableException("bad body"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("bad body");
    }

    @Test
    void missingUserMapsToUnauthorized() {
        ResponseEntity<String> response =
                handler.handleUserNotFound(new UserNotFoundException("missing"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isEqualTo("missing");
    }

    @Test
    void genericFailureMapsToInternalServerError() {
        ResponseEntity<String> response =
                handler.handleGenericException(new RuntimeException("boom"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("Internal server error");
    }
}
