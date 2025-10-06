package com.example.securityjwt.service;

import com.example.securityjwt.module.RefreshToken;
import com.example.securityjwt.module.User;
import com.example.securityjwt.repository.IRefreshTokenRepository;
import com.example.securityjwt.repository.IUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    private final IRefreshTokenRepository refreshTokenRepository;
    private final IUserRepository userRepository;

    @Value("${jwt.refresh.exp}")
    private long REFRESH_EXP;

    public AuthService(IRefreshTokenRepository rtr, IUserRepository ur){
        this.refreshTokenRepository = rtr;
        this.userRepository = ur;
    }

    public String createRefreshToken(User user){
        String token = UUID.randomUUID().toString();
        RefreshToken rt = RefreshToken.builder()
                .token(token)
                .user(user)
                .expiryDate(Instant.now().plusMillis(REFRESH_EXP))
                .build();
        refreshTokenRepository.save(rt);
        return token;
    }

    public Optional<RefreshToken> findByToken(String token){ return refreshTokenRepository.findByToken(token); }

    public void deleteByUser(User user){ refreshTokenRepository.deleteByUser(user); }
}
