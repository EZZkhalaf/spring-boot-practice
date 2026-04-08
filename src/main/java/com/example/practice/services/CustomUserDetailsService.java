package com.example.practice.services;

import com.example.practice.dto.CustomUserPrincipal;
import com.example.practice.entities.User;
import com.example.practice.exceptions.NotFoundException;
import com.example.practice.repositories.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepo;

    public CustomUserDetailsService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepo.findByName(username).orElseThrow(()-> new NotFoundException("User not found"));

        return  CustomUserPrincipal.create(user );
    }
}
