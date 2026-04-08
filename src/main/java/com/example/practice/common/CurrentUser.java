package com.example.practice.common;


import com.example.practice.dto.CustomUserPrincipal;
import com.example.practice.entities.User;
import com.example.practice.exceptions.NotFoundException;
import com.example.practice.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class CurrentUser {
    private UserRepository userRepository;
    public User get(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        CustomUserPrincipal principal = (CustomUserPrincipal) auth.getPrincipal();

        return principal.getUser();
    }


    public boolean isAdmin(){
        User user = userRepository
                .findById(get().getId())
                .orElseThrow(()-> new NotFoundException("User not found to check if admin."));

        return user.getRole().getName().equalsIgnoreCase("ADMIN");
    }


}
