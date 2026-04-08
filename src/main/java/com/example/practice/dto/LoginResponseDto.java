package com.example.practice.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponseDto {

    private UserDto user;
    private  String jwtToken;
    private String sessionId;
}
