package com.example.practice.services;


import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@AllArgsConstructor
public class RateLimiterService {
    private final Map<String , RequestInfo> store = new ConcurrentHashMap<>();

    private static final int REQUESTS_LIMIT = 5;
    private static final int BAN_SECONDS = 30;



    public boolean isAllowed(HttpServletRequest req){


        String key = "register:"+req.getRemoteAddr();


        long now = Instant.now().getEpochSecond();

        RequestInfo info = store.compute(key , (k,old)->{
            if(old == null || now >= old.windowStart + BAN_SECONDS){
                return new RequestInfo(now , 1);
            }

            old.count ++ ;
            return old;
        });

        return info.count <= REQUESTS_LIMIT;
    }

    @AllArgsConstructor
    private static class RequestInfo{
        long windowStart;
        int count;
    }


}
