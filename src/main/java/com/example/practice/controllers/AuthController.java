package com.example.practice.controllers;

import com.example.practice.dto.*;
import com.example.practice.entities.User;
import com.example.practice.exceptions.MyForbiddenException;
import com.example.practice.services.AuthServices;
import com.example.practice.services.RateLimiterService;
import com.example.practice.services.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.convert.Bucket;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.NoSuchAlgorithmException;



@RestController
@RequestMapping("/auth")
@AllArgsConstructor

@Slf4j
public class AuthController {

    private AuthServices authServices;
    private RateLimiterService rateLimiterService;

    @PostMapping("/register")
    public ResponseDto<UserDto> register(@Valid @RequestBody RegisterDto dto) {


        return authServices.register(dto);


    }


    @PostMapping("/login")
    public ResponseDto<LoginOtpResponseDto> login(@Valid @RequestBody LoginDto dto, HttpServletRequest req) throws NoSuchAlgorithmException {

        boolean allowed = rateLimiterService.isAllowed(req);

        if (!allowed)
            throw new MyForbiddenException("Too many requests");
        return authServices.login(dto);
    }

    @PostMapping("/otp")
    public ResponseDto<LoginResponseDto> signinOtp(@RequestBody SignInOtpRequestDto dto, HttpServletRequest req) {
        return authServices.signInWithOtp(dto, req);
    }


    @GetMapping("/status")
    public ResponseDto<String> checkAuthStatus() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return new ResponseDto<>(200, "SUCCESS", "Authenticated as: " + auth.getName());
        }
        return new ResponseDto<>(401, "Not authenticated", null);
    }

    @GetMapping("/logout")
    public ResponseEntity<ResponseDto<Void>> logout(@AuthenticationPrincipal CustomUserPrincipal userPrincipal) {
        try {
            if (userPrincipal == null) {
                log.warn("Logout attempted with no authentication");
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(new ResponseDto<>(401, "UNAUTHORIZED - Please login first", null));
            }

            Long userId = userPrincipal.getId();
            log.info("User logging out: {}", userId);

            ResponseDto<Void> response = authServices.logout(userId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error during logout", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseDto<>(500, "ERROR - " + e.getMessage(), null));
        }
    }
}
