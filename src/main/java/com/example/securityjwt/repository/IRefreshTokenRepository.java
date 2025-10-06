package com.example.securityjwt.repository;

import com.example.securityjwt.module.RefreshToken;
import com.example.securityjwt.module.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IRefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
}
