package com.lostandfound.network.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.lostandfound.network.model.User;

public interface UserRepository extends JpaRepository<User, Long>{

    Optional<User> findByEmail(String email);
    
}
