package com.example.securityjwt.aspect;

import com.example.securityjwt.service.AuditService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class AuditAspect {
    private final AuditService auditService;
    public AuditAspect(AuditService s){ this.auditService = s; }

    // Ghi log sau mọi controller public methods (ví dụ) - bạn có thể điều chỉnh pointcut
    @AfterReturning("execution(* com.example.securityjwt.controller.*.*(..))")
    public void afterController(JoinPoint jp){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String user = (auth!=null) ? auth.getName() : "anonymous";
        String action = jp.getSignature().toShortString();
        auditService.log(user, "CALL", action);
    }
}
