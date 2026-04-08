package com.example.practice.dto;


import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class LoginOtpResponseDto {
    private String email ;
    private String notifiationId ;

}
