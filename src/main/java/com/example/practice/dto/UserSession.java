package com.example.practice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSession {

    private Long userId;
    private String username;
    private String token;
    private Instant createdAt;
    private Instant lastAccessedAt;
    private String ipAddress;
    private String userAgent;
}