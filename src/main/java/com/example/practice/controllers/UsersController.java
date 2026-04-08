package com.example.practice.controllers;


import com.example.practice.common.CurrentUser;
import com.example.practice.dto.*;
import com.example.practice.entities.User;
import com.example.practice.services.UserServices;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UsersController {

    private UserServices userServices;
    private CurrentUser currentUser;


    @GetMapping("/")
    public ResponseDto<PaginationDto<UserDto>>  getUsers (@RequestParam(name = "page" , defaultValue = "0" , required = false) int page ,
                            @RequestParam(name = "size" , defaultValue = "3" , required = false) int size
                            ){
        return userServices.getAllUsers(page , size);
    }


    @PostMapping("/assign-role")
    public ResponseDto<UserDto> assignRoleToUser(@RequestBody AssignRoleDto dto ){

        return userServices.assignRoleToUser(dto.getUserId() , dto.getRoleName() , currentUser.get());
    }



}
