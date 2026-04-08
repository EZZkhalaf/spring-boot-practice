package com.example.practice.dto;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDto {

    @NotNull(message = "Name cannot be null")
    private String name;

    @NotNull(message = "Password cannot be null")
    @Size(min = 8, message = "Password must be atleast 8 length")
    private String password;


    @NotNull(message = "email required")
    @Email
    private String email;


}
