package com.example.securityjwt.service;

import com.example.securityjwt.module.Product;
import com.example.securityjwt.module.User;
import com.example.securityjwt.repository.IProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final IProductRepository repo;
    public ProductService(IProductRepository repo){ this.repo = repo; }

    public Product create(Product p){ return repo.save(p); }
    public List<Product> list(){ return repo.findAll(); }
    public Product get(Long id){ return repo.findById(id).orElseThrow(); }
    public void delete(Long id){ repo.deleteById(id); }
}
