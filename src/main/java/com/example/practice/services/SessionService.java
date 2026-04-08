package com.example.practice.services;


import com.example.practice.dto.UserSession;
import com.example.practice.entities.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.netty.util.Timeout;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mapping.PropertyReferenceException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionService {
    private final RedisTemplate<String, Object> template;

    private static final long SESSION_TIMEOUT_HOURS = 24;


    public UserSession createSession(Long userId, String username, String token, String ipAddress, String userAgent) {
        String sessionKey = getSessionKey(userId);

        UserSession userSession = UserSession.builder()

                .userId(userId)
                .username(username)
                .token(token)
                .createdAt(Instant.now())
                .lastAccessedAt(Instant.now())
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();

        template.opsForValue().set(sessionKey, userSession, SESSION_TIMEOUT_HOURS, TimeUnit.HOURS);

        log.info("Session Created with userrrrr{}  with this key : {}", username, sessionKey);
        return userSession;
    }


    public UserSession getSession(Long userId) {
        String sessionKey = getSessionKey(userId);
        Object sessionObj = template.opsForValue().get(sessionKey);


        if (sessionObj instanceof Map) {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.convertValue(sessionObj, UserSession.class);
        }

        log.debug("Session not found for user id :{}", userId);
        return null;
    }


    public boolean isValidSession(Long userId) {
        UserSession session = getSession(userId);
        if (session == null) {
            log.debug("Session not found for user id : {}", userId);
            return false;
        }

        Instant now = Instant.now();
        Instant createdAt = session.getCreatedAt();


        if (createdAt == null) {
            log.warn("Session doesnt have created at field , the field is null");
            return false;
        }


        long hoursSinceCreation = java.time.Duration.between(createdAt, now).toHours();

        if (hoursSinceCreation >= SESSION_TIMEOUT_HOURS) {
            log.info("Session expired for user ID: {}, age: {} hours", userId, hoursSinceCreation);
            // Delete expired session
            deleteSession(userId);
            return false;
        }


        updateLastAccessed(userId);
        return true;
    }


    public void updateLastAccessed(Long userId){
        String sessionKey = getSessionKey(userId);
        UserSession userSession = getSession(userId);
        if(userSession != null ){
            userSession.setLastAccessedAt(Instant.now());
            template.opsForValue().set(sessionKey, userSession, SESSION_TIMEOUT_HOURS, TimeUnit.HOURS);
            log.debug("Updated last accessed for user ID: {}", userId);
        }
    }



    public void deleteSession(Long userId){
        String sessionKey = getSessionKey(userId);
        template.delete(sessionKey);
        log.info("Session deleted for user ID: {}", userId);

    }
    public String getSessionKey(Long userId) {
        return "session:" + userId;
    }


}
