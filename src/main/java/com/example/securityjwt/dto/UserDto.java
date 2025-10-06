package com.example.securityjwt.dto;

import com.example.securityjwt.module.Role;
import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String username;
    private String email;
    private Role role;
    private boolean enabled;

    public static UserDto from(com.example.securityjwt.module.User u){
        UserDto d = new UserDto();
        d.setId(u.getId()); d.setUsername(u.getUsername()); d.setEmail(u.getEmail());
        d.setRole(u.getRole()); d.setEnabled(u.isEnabled());
        return d;
    }
}
