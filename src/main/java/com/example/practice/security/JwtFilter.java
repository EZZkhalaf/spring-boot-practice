package com.example.practice.security;

import com.example.practice.dto.CustomUserPrincipal;
import com.example.practice.dto.UserSession;
import com.example.practice.services.CustomUserDetailsService;
import com.example.practice.services.SessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@AllArgsConstructor
@Slf4j
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final SessionService sessionService;
    private final CustomUserDetailsService customUserDetailsService;



    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getServletPath();
        log.debug("Processing servlet path : {}", path);

        if (isPublicEndpoint(path)) {
            log.debug("Skipping authentication for public endpoint: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        String token = extractToken(request);
        if (token == null) {
            log.debug("No token found in request");
            filterChain.doFilter(request, response);
            return;
        }

        String username = null;

        try {
            username = jwtUtil.extractUsername(token);
            log.debug("Extracted username: {} from token", username);


        } catch (Exception e) {
            log.error("Failed to extract username from token", e);
            sendUnauthorized(response, "Invalid token");
            return;
        }


        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
            if (!jwtUtil.isTokenValid(token, userDetails)) {
                sendUnauthorized(response, "Invalid Token");
                return;
            }

            CustomUserPrincipal customUserPrincipal = (CustomUserPrincipal) userDetails;
            Long userId = customUserPrincipal.getId();

            UserSession session = sessionService.getSession(userId);


            if (session == null) {
                log.warn("No session found in the redis for user: {}", username);
                sendUnauthorized(response, "No active session found");
                return;
            }

            if (!sessionService.isValidSession(userId)) {
                log.warn("Session not valid in Redis for user: {}", username);
                sendUnauthorized(response, "Session not valid");
                return;
            }


            if (!token.equals(session.getToken())) {
                log.warn("Token doesnt equals for user: {}", username);
                sendUnauthorized(response, "token incorrect");
                return;
            }


            log.info("User authenticated successfully: {}", username);


            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authToken);


        }

        filterChain.doFilter(request, response);


    }


    public String extractToken(HttpServletRequest req) {
        String auth = req.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }

        return null;
    }

    private boolean isPublicEndpoint(String path) {
        return
                path.equals("/auth/login") ||
                path.equals("/auth/register") ||
                path.startsWith("/role") ||
                path.startsWith("/public") ||
                path.equals("/");
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(String.format("{\"error\": \"%s\"}", message));
    }
}