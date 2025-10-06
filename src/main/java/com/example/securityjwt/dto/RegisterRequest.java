package com.example.securityjwt.dto;

import com.example.securityjwt.module.Role;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String email;
    private Role role;
}
