package com.scaler.capstone.userauth.dto;

import com.scaler.capstone.userauth.model.Role;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserDto {
    private Long id;
    private String emailId;
    private Role role;
}
