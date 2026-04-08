package com.example.practice.dto;


import lombok.Data;

@Data

public class SignInOtpRequestDto {

    private String otp;
    private String email ;
    private String notifiationId ;
}
