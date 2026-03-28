package com.microserviceproject.user.service.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microserviceproject.user.service.entity.User;

public interface UserRepo extends JpaRepository<User,String> {

	boolean existsByEmail(String email);

	Optional<User> findByEmail(String username);

}
