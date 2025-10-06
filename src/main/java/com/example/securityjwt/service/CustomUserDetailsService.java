package com.example.securityjwt.service;

import com.example.securityjwt.module.User;
import com.example.securityjwt.repository.IUserRepository;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final IUserRepository userRepo;
    public CustomUserDetailsService(IUserRepository repo){ this.userRepo = repo; }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepo.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("Not found"));
        return org.springframework.security.core.userdetails.User
                .withUsername(u.getUsername())
                .password(u.getPassword())
                .roles(u.getRole().name().replace("ROLE_",""))
                .disabled(!u.isEnabled())
                .build();
    }
}
