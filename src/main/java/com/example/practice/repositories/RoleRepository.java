package com.example.practice.repositories;

import com.example.practice.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {


//    Role findByName(String name);



    boolean existsByName(String name );

    Optional<Role> findByName(String name );
}
