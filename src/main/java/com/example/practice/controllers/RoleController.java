package com.example.practice.controllers;


import com.example.practice.dto.CreateRoleDto;
import com.example.practice.dto.ResponseDto;
import com.example.practice.dto.RoleDto;
import com.example.practice.services.UserServices;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/role")
@AllArgsConstructor
public class RoleController {
    private UserServices userServices;


    @PostMapping("/")
    public ResponseDto<RoleDto> addRole(@RequestBody CreateRoleDto dto , Authentication  auth){
        return userServices.addRole(dto);
    }
}
