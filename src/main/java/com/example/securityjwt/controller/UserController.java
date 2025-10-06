package com.example.securityjwt.controller;

import com.example.securityjwt.dto.UserDto;
import com.example.securityjwt.module.User;
import com.example.securityjwt.repository.IUserRepository;
import com.example.securityjwt.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {
    private final IUserRepository userRepository;
    private final AuditService auditService;

    public UserController(IUserRepository repo, AuditService auditService){ this.userRepository = repo; this.auditService = auditService; }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication auth){
        User u = userRepository.findByUsername(auth.getName()).orElseThrow();
        return ResponseEntity.ok(UserDto.from(u));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMe(Authentication auth, @RequestBody UserDto dto) {
        User u = userRepository.findByUsername(auth.getName()).orElseThrow();
        u.setEmail(dto.getEmail());
        userRepository.save(u);
        auditService.log(u.getUsername(),"UPDATE_PROFILE","Update email");
        return ResponseEntity.ok(UserDto.from(u));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<UserDto> allUsers(){
        return userRepository.findAll().stream().map(UserDto::from).collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/lock")
    public ResponseEntity<?> lock(@PathVariable Long id, @RequestParam boolean lock) {
        User u = userRepository.findById(id).orElseThrow();
        u.setEnabled(!lock ? true : false);
        userRepository.save(u);
        auditService.log("admin","LOCK_USER","id="+id+" lock="+lock);
        return ResponseEntity.ok(Map.of("msg","updated"));
    }
}
