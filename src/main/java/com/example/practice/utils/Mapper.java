package com.example.practice.utils;

import com.example.practice.dto.RoleDto;
import com.example.practice.dto.UserDto;
import com.example.practice.entities.Role;
import com.example.practice.entities.User;
import org.springframework.stereotype.Component;


@Component
public class Mapper {



    public RoleDto mapToRoleDto(Role role){
        RoleDto roleDto = new RoleDto();
        roleDto.setRoleName(role.getName());
        roleDto.setId(role.getId());
        return roleDto;
    }


    public UserDto mapToUserDto(User user){
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setBalance(user.getBalance());

        if (user.getRole() != null) {
            dto.setRoleName(user.getRole().getName());
            dto.setRoleId((int) user.getRole().getId());
        }

        return dto;
    }
}
