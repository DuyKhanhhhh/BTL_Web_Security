package com.example.securityjwt.controller;

import com.example.securityjwt.dto.*;
import com.example.securityjwt.module.User;
import com.example.securityjwt.module.Role;
import com.example.securityjwt.repository.IUserRepository;
import com.example.securityjwt.service.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authManager;
    private final JwtService jwtService;
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final AuditService auditService;

    public AuthController(AuthenticationManager am, JwtService js, IUserRepository ur, PasswordEncoder pe, AuthService as, AuditService auditService){
        this.authManager = am; this.jwtService = js; this.userRepository = ur; this.passwordEncoder = pe; this.authService = as; this.auditService = auditService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest r) {
        //Check xem có người dùng đấy chưa nếu có thông báo đã có người dùng đấy rồi
        if (userRepository.findByUsername(r.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "username exists"));
        }
        User u = User.builder()
                .username(r.getUsername())
                .password(passwordEncoder.encode(r.getPassword()))
                .email(r.getEmail())
                .role(r.getRole() == null ? Role.ROLE_USER : r.getRole())
                .enabled(true)
                .build();
        userRepository.save(u);
        auditService.log(u.getUsername(), "REGISTER", "User registered");
        return ResponseEntity.ok(Map.of("msg", "registered"));
    }

        @PostMapping("/login")
        public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        //Ktra DB tài khoàn và mk
            authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
            User user = userRepository.findByUsername(req.getUsername()).get();
            String access = jwtService.generateAccessToken(user.getUsername());
            String refresh = authService.createRefreshToken(user);
            auditService.log(user.getUsername(), "LOGIN", "User login");
            return ResponseEntity.ok(new AuthResponse(access, refresh));
        }

        @PostMapping("/refresh")
        public ResponseEntity<?> refresh(@RequestBody Map<String,String> body) {
            String token = body.get("refreshToken");
            return authService.findByToken(token)
                    .filter(rt -> rt.getExpiryDate().isAfter(java.time.Instant.now()))
                    .map(rt -> {
                        String access = jwtService.generateAccessToken(rt.getUser().getUsername());
                        return ResponseEntity.ok(Map.of("accessToken", access));
                    }).orElseGet(() -> ResponseEntity.status(401).body(Map.of("error", "invalid refresh token")));
        }
    }
