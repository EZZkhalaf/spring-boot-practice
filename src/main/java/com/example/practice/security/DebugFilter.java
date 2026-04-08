package com.example.practice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Slf4j
public class DebugFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
//        log.info("=========================================");
//        log.info("DEBUG FILTER - Request to: {}", request.getRequestURI());
//        log.info("Method: {}", request.getMethod());
//        log.info("Headers: {}", request.getHeader("Authorization"));
//        log.info("=========================================");

        filterChain.doFilter(request, response);
    }
}