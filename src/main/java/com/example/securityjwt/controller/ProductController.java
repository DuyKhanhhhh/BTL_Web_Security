package com.example.securityjwt.controller;

import com.example.securityjwt.module.Product;
import com.example.securityjwt.module.User;
import com.example.securityjwt.repository.IProductRepository;
import com.example.securityjwt.repository.IUserRepository;
import com.example.securityjwt.service.AuditService;
import com.example.securityjwt.util.HashUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

import java.io.*;
import java.nio.file.*;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final IProductRepository productRepository;
    private final IUserRepository userRepository;
    private final AuditService auditService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public ProductController(IProductRepository pr, IUserRepository ur, AuditService auditService){
        this.productRepository = pr; this.userRepository = ur; this.auditService = auditService;
    }

    @GetMapping
    public List<Product> all(){ return productRepository.findAll(); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Product create(@RequestBody Product p, Authentication auth){
        productRepository.save(p);
        auditService.log(auth.getName(),"CREATE_PRODUCT","id="+p.getId());
        return p;
    }

    @PostMapping("/{id}/upload")
    public ResponseEntity<?> uploadFile(@PathVariable Long id, @RequestParam("file") MultipartFile file, Authentication auth) throws IOException {
        Product p = productRepository.findById(id).orElseThrow();
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        // owner or admin
        boolean isOwner = p.getOwner()!=null && p.getOwner().getUsername().equals(user.getUsername());
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isOwner && !isAdmin) return ResponseEntity.status(403).body("Not allowed");

        Files.createDirectories(Paths.get(uploadDir));
        String fname = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path pth = Paths.get(uploadDir).resolve(fname);
        Files.write(pth, file.getBytes(), StandardOpenOption.CREATE);

        String sha256 = HashUtil.sha256(file.getBytes());
        p.setFilePath(pth.toString());
        p.setFileHash(sha256);
        productRepository.save(p);
        auditService.log(auth.getName(),"UPLOAD_FILE","productId="+id);
        return ResponseEntity.ok(Map.of("fileHash", sha256));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> download(@PathVariable Long id) throws IOException {
        Product p = productRepository.findById(id).orElseThrow();
        if (p.getFilePath() == null) return ResponseEntity.notFound().build();
        Path path = Paths.get(p.getFilePath());
        byte[] data = Files.readAllBytes(path);
        String sha = HashUtil.sha256(data);
        if (!sha.equals(p.getFileHash())) return ResponseEntity.status(409).body("File integrity mismatch");
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.attachment().filename(path.getFileName().toString()).build());
        return ResponseEntity.ok().headers(headers).contentLength(data.length).contentType(MediaType.APPLICATION_OCTET_STREAM).body(data);
    }
}
