package com.example.practice.dto;


import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class AssignRoleDto {
    @NotNull(message = "user id must be provided")
    private  Long userId ;
    @NotNull(message = "role name must be provided")
    private String roleName ;

}
