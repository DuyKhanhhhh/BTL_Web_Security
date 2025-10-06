package com.example.securityjwt.repository;

import com.example.securityjwt.module.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IProductRepository extends JpaRepository<Product, Long> {}
