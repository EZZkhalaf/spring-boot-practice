package com.example.practice.services;


import com.example.practice.entities.Role;
import com.example.practice.repositories.RoleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class RoleService {
    private RoleRepository roleRepository;
    protected static final  String defaultRole = "EMPLOYEE";

    public Role findOrCreatDefaulteRole( ){
        Optional<Role> optionalRole = roleRepository.findByName(defaultRole);
        if(optionalRole.isEmpty()){
           Role newRole = new Role();
           newRole.setName(defaultRole);
           return roleRepository.save(newRole);
        }
        return optionalRole.get();
    }


}
