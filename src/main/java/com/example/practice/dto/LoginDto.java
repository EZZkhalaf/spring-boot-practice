package com.example.practice.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginDto {


    @NotNull(message = "User name cannot be null")
    private String name ;

    @NotNull(message = "email cannot be null")
    private String email;


    @NotNull(message = "Password cannot be null")
    @Size(min = 8 , message = "Password must be atleast 8 characters")
    private String password;
}
