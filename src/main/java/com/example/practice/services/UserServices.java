package com.example.practice.services;


import com.example.practice.annotations.AdminOnly;
import com.example.practice.common.CurrentUser;
import com.example.practice.dto.*;
import com.example.practice.entities.Role;
import com.example.practice.entities.User;
import com.example.practice.exceptions.*;
import com.example.practice.repositories.RoleRepository;
import com.example.practice.repositories.UserRepository;
import com.example.practice.utils.Mapper;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;

@Service
@AllArgsConstructor
public class UserServices {

    private RoleRepository roleRepository;
    private Mapper mapper;
    private UserRepository userRepository;
    private CurrentUser currentUser;


    private RedisTemplate<String ,  Object> template;

    // Add logging to see if method is called twice
    @Transactional
    public ResponseDto<RoleDto> addRole(CreateRoleDto dto) {
        Role role = new Role();
        role.setName(dto.getRoleName());

        if (roleRepository.existsByName(dto.getRoleName()))
            throw new AlreadyExistsException("Role Already Exists");

        Role savedRole = roleRepository.save(role);


        RoleDto roleDto = mapper.mapToRoleDto(savedRole);
        return new ResponseDto<>(200, "SUCCESS", roleDto);
    }



    public ResponseDto<PaginationDto<UserDto>> getAllUsers(int page, int size) {
        String cacheKey = usersCacheKey(page,size);

        Object cachedData = template.opsForValue().get(cacheKey);

        if(cachedData != null ){
            return (ResponseDto<PaginationDto<UserDto>>) cachedData;
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findAll(pageable);

        List<UserDto> users = userPage.getContent().stream().map(user -> mapper.mapToUserDto(user)).toList();


        ResponseDto<PaginationDto<UserDto>> response = new ResponseDto<>(200 , "SUCCESS" ,
                PaginationDto.<UserDto>builder()
                        .content(users)
                        .page(userPage.getNumber())
                        .size(userPage.getSize())
                        .totalPages(userPage.getTotalPages())
                        .totalElements(userPage.getTotalElements())
                        .last(userPage.isLast())
                        .build()
        );

        template.opsForValue().set(
                cacheKey,
                response ,
                Duration.ofMinutes(10)
        );



        return response;
    }


    @AdminOnly
    public ResponseDto<UserDto> assignRoleToUser(long userId , String roleName , User sender){
        if(!currentUser.isAdmin())
            throw new MyForbiddenException("You must be admin to assign roles");

        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User Not Found."));
        Role role = roleRepository.findByName(roleName).orElseThrow(()-> new NotFoundException("Role Not Found."));

        if(user.getRole().equals(role)){
            throw  new ConflictException("User Already Has The Role");
        }

        user.setRole(role);

        User savedUser = userRepository.save(user);

        UserDto mappedUser = mapper.mapToUserDto(savedUser);
        return new ResponseDto<>(200 , "SUCCESS" , mappedUser);
    }


    private String usersCacheKey(int page , int size){
        return "users:page:"+page+":size:"+size;
    }





}
