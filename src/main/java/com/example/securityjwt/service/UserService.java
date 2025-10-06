package com.example.securityjwt.service;

import com.example.securityjwt.module.User;
import com.example.securityjwt.repository.IUserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    private final IUserRepository repo;
    public UserService(IUserRepository repo){ this.repo = repo; }
    public User save(User u){ return repo.save(u); }
    public Optional<User> findByUsername(String username){ return repo.findByUsername(username); }
    public List<User> findAll(){ return repo.findAll(); }
    public Optional<User> findById(Long id){ return repo.findById(id); }
}
