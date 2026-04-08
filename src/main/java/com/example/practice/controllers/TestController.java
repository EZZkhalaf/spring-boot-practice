package com.example.practice.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/public/test")
    public String publicTest() {
        return "Public endpoint - works without auth";
    }

    @GetMapping("/test/auth-status")
    public String authStatus() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return "✅ Authenticated as: " + auth.getName();
        }
        return "❌ Not authenticated";
    }

    @GetMapping("/test/secure")
    public String secureEndpoint() {
        return "✅ You have access to secure endpoint!";
    }
}